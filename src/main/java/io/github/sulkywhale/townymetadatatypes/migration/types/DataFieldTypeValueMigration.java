package io.github.sulkywhale.townymetadatatypes.migration.types;

import com.palmergames.bukkit.towny.object.TownyObject;
import com.palmergames.bukkit.towny.object.metadata.CustomDataField;
import io.github.sulkywhale.townymetadatatypes.migration.DataFieldMigrationException;

import java.util.function.Function;

public class DataFieldTypeValueMigration<R extends CustomDataField<T>, S extends CustomDataField<U>, T, U> extends DataFieldMigration<R> {

    private final Class<S> oldCustomDataFieldClass;
    private final String key;
    private final Function<U, T> transformation;

    public DataFieldTypeValueMigration(Class<R> newCustomDataFieldClass, Class<S> oldCustomDataFieldClass, String key, Function<U, T> transformation) throws DataFieldMigrationException {
        super(newCustomDataFieldClass);
        this.oldCustomDataFieldClass = oldCustomDataFieldClass;
        this.key = key;
        this.transformation = transformation;
    }

    @Override
    public String getName() {
        return "type value";
    }

    @Override
    public boolean migrate(TownyObject object) throws DataFieldMigrationException {
        try {
            if (!object.hasMeta(key, oldCustomDataFieldClass))
                return false;

            S meta = object.getMetadata(key, oldCustomDataFieldClass);
            R customDataField = (R) getCustomDataFieldConstructor().newInstance(key, transformation.apply(meta.getValue()), getLabelOrNull(meta));
            object.addMetaData(customDataField);
            return true;
        } catch (ReflectiveOperationException e) {
            throw new DataFieldMigrationException(e);
        }
    }
}
