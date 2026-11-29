package io.github.sulkywhale.townymetadatatypes.migration;

import com.palmergames.bukkit.towny.TownyUniverse;
import com.palmergames.bukkit.towny.event.LoadedMetadataEvent;
import com.palmergames.bukkit.towny.object.TownyObject;
import com.palmergames.bukkit.towny.object.metadata.CustomDataField;
import com.palmergames.bukkit.towny.object.metadata.DataFieldDeserializer;
import com.palmergames.bukkit.towny.object.metadata.MetadataLoader;
import io.github.sulkywhale.townymetadatatypes.migration.types.DataFieldKeyMigration;
import io.github.sulkywhale.townymetadatatypes.migration.types.DataFieldMigration;
import io.github.sulkywhale.townymetadatatypes.migration.types.DataFieldTypeValueMigration;
import io.github.sulkywhale.townymetadatatypes.migration.types.DataFieldValueMigration;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.stream.Stream;

@SuppressWarnings("unused")
public final class DataFieldMigrator implements Listener {

    private final List<DataFieldMigration<?>> dataFieldMigrations = new ArrayList<>();
    private final JavaPlugin plugin;

    public DataFieldMigrator(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Check whether Towny objects have metadata that is associated with a {@link CustomDataField} that is being migrated away from.
     *
     * @param key       The key of the metadata to check for.
     * @param oldTypeID The old data field typeID associated with the {@link CustomDataField} being migrated away from.
     * @return whether there are Towny objects with metadata types associated with the {@link CustomDataField} being migrated away from.
     */
    public static boolean requiresTypeMigration(String key, String oldTypeID) {
        return checkForAnyTownyObjects(TownyUniverse.getInstance(), object -> object.hasMeta(key) && object.getMetadata(key).getTypeID().equals(oldTypeID));
    }

    /**
     * Check whether Towny objects have metadata that is associated to a key that is being migrated away from.
     *
     * @param oldKey The old key of the metadata that is being migrated away from.
     * @return whether there are Towny objects with metadata associated with the key being migrated away from.
     */
    public static boolean requiresKeyMigration(String oldKey) {
        return checkForAnyTownyObjects(TownyUniverse.getInstance(), object -> object.hasMeta(oldKey));
    }

    /**
     * Register a data field type migration for a {@link CustomDataField} that has the same underlying value type as the new {@link CustomDataField} type.
     * <p>
     * The migration to the new {@link CustomDataField} will be done automatically when you save the metadata using a key that was previously linked to the {@link CustomDataField} being migrating away from.
     *
     * @param oldTypeID       The typeID of the old {@link CustomDataField} to migrate away from.
     * @param oldDeserializer The deserializer of the old {@link CustomDataField} to migrate away from.
     * @param <T>             The {@link CustomDataField} type that shares the same underlying value type.
     */
    public static <T extends CustomDataField<?>> void registerTypeMigration(String oldTypeID, DataFieldDeserializer<T> oldDeserializer) {
        MetadataLoader.getInstance().registerDeserializer(oldTypeID, oldDeserializer);
    }

    /**
     * Check whether a condition is true for any of the Towny objects.
     *
     * @param townyUniverse The {@link TownyUniverse}.
     * @param condition     The condition to check if it is true for any of the Towny objects.
     * @return whether the condition is true for any of the Towny objects.
     */
    private static boolean checkForAnyTownyObjects(TownyUniverse townyUniverse, Predicate<TownyObject> condition) {
        return streamAllTownyObjects(townyUniverse).anyMatch(condition);
    }

    /**
     * Run an action for all the Towny objects.
     *
     * @param townyUniverse The {@link TownyUniverse}.
     * @param action        The action to be run on all the Towny objects.
     */
    private static void runForAllTownyObjects(TownyUniverse townyUniverse, Consumer<TownyObject> action) {
        streamAllTownyObjects(townyUniverse).forEach(action);
    }

    /**
     * Get a Stream of all the Towny objects.
     *
     * @param townyUniverse The {@link TownyUniverse}.
     * @return a {@link Stream} of all the Towny objects.
     */
    private static Stream<TownyObject> streamAllTownyObjects(TownyUniverse townyUniverse) {
        List<Function<TownyUniverse, Collection<? extends TownyObject>>> townyObjectListGetter = List.of(
                TownyUniverse::getResidents,
                TownyUniverse::getTowns,
                TownyUniverse::getNations,
                universe -> universe.getTownBlocks().values(),
                TownyUniverse::getGroups,
                TownyUniverse::getDistricts,
                TownyUniverse::getTownyWorlds
        );

        return townyObjectListGetter.stream().map(listGetter -> listGetter.apply(townyUniverse)).flatMap(Collection::stream);
    }

    /**
     * Register a data field key migration for a {@link CustomDataField} to change the key of the metadata.
     * <p>
     * This object needs to be registered as an event listener for the migration to happen when Towny has fully loaded all metadata.
     *
     * @param oldKey               The old key of the {@link CustomDataField} to migrate away from.
     * @param newKey               The new key for the {@link CustomDataField} to migrate to.
     * @param customDataFieldClass The {@link CustomDataField} class of the metadata associated with the keys.
     */
    public void registerKeyMigration(String oldKey, String newKey, Class<? extends CustomDataField<?>> customDataFieldClass) {
        try {
            dataFieldMigrations.add(new DataFieldKeyMigration<>(customDataFieldClass, oldKey, newKey));
        } catch (DataFieldMigrationException e) {
            plugin.getLogger().warning(e.getMessage());
        }
        registerListener();
    }

    /**
     * Register a data field value migration for a {@link CustomDataField} to change the value of the metadata.
     *
     * @param key                  The key of the {@link CustomDataField} to change the value of.
     * @param transformation       The transformation to be applied to the value of the {@link CustomDataField}.
     * @param matchCriteria        The criteria to return true if the value needs to be migrated.
     * @param customDataFieldClass The {@link CustomDataField} class of the metadata associated with the keys.
     * @param <T>                  The type of the value of the {@link CustomDataField}.
     */
    public <T> void registerValueMigration(String key, UnaryOperator<T> transformation, Predicate<T> matchCriteria, Class<? extends CustomDataField<T>> customDataFieldClass) {
        try {
            dataFieldMigrations.add(new DataFieldValueMigration<>(customDataFieldClass, key, transformation, matchCriteria));
        } catch (DataFieldMigrationException e) {
            plugin.getLogger().warning(e.getMessage());
        }
        registerListener();
    }

    /**
     * Register a data field type value migration for a {@link CustomDataField} that has a different underlying type and value as the new {@link CustomDataField} type.
     *
     * @param key The key of the {@link  CustomDataField} to change the type and value of.
     * @param oldTypeID The old data field typeID associated with the {@link CustomDataField} being migrated away from.
     * @param oldDeserializer The deserializer of the old {@link CustomDataField} to migrate away from.
     * @param oldCustomDataFieldClass The old {@link CustomDataField} class of the metadata associated with the keys being migrated away from.
     * @param newCustomDataFieldClass The new {@link CustomDataField} class to migrate to.
     * @param transformation The transformation to be applied to the value of the {@link CustomDataField}.
     * @param <R> The type the old {@link CustomDataField} being migrated away from.
     * @param <S> The type of the new {@link CustomDataField} being migrated to.
     * @param <T> The type of the value of the old {@link CustomDataField} being migrated away from.
     * @param <U> The type of the value of the new {@link CustomDataField} being migrated to.
     */
    public <R extends CustomDataField<T>, S extends CustomDataField<U>, T, U> void registerTypeValueMigration(String key, String oldTypeID, DataFieldDeserializer<R> oldDeserializer, Class<R> oldCustomDataFieldClass, Class<S> newCustomDataFieldClass, Function<T, U> transformation) {
        registerTypeMigration(oldTypeID, oldDeserializer);
        try {
            dataFieldMigrations.add(new DataFieldTypeValueMigration<>(newCustomDataFieldClass, oldCustomDataFieldClass, key, transformation));
        } catch (DataFieldMigrationException e) {
            plugin.getLogger().warning(e.getMessage());
        }
        registerListener();
    }

    @EventHandler
    public void onLoadedMetadata(LoadedMetadataEvent event) {
        Bukkit.getServer().getAsyncScheduler().runNow(plugin, task -> {
            plugin.getLogger().info("Migrating metadata...");
            long start = System.currentTimeMillis();
            TownyUniverse townyUniverse = TownyUniverse.getInstance();
            if (dataFieldMigrations.isEmpty()) {
                plugin.getLogger().warning("No migrations were registered.");
                return;
            }
            for (DataFieldMigration<?> migration : dataFieldMigrations) {
                AtomicInteger counter = new AtomicInteger(0);
                runForAllTownyObjects(townyUniverse, townyObject -> {
                    try {
                        if (!migration.migrate(townyObject))
                            return;
                    } catch (DataFieldMigrationException e) {
                        plugin.getLogger().log(Level.WARNING, String.format("An error occurred while performing a %s migration for metadata type %s: ", migration.getName(), migration.getCustomDataFieldName()), e.getCause());
                    }

                    counter.incrementAndGet();
                    townyObject.save();
                });
                plugin.getLogger().info(String.format("Migrated %s Towny objects for %s %s migration.", counter, migration.getCustomDataFieldName(), migration.getName()));
            }
            plugin.getLogger().info(String.format("Completed migrating metadata in %s ms.", System.currentTimeMillis() - start));
        });
    }

    private void registerListener() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }
}
