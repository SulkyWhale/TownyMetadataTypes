package io.github.sulkywhale.townymetadatatypes.migration.types;

import com.palmergames.bukkit.towny.object.TownyObject;
import com.palmergames.bukkit.towny.object.metadata.CustomDataField;
import io.github.sulkywhale.townymetadatatypes.migration.DataFieldMigrationException;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public abstract class DataFieldMigration<T extends CustomDataField<?>> {

    private final Class<T> customDataFieldClass;
    private final Constructor<T> customDataFieldConstructor;

    public DataFieldMigration(Class<T> customDataFieldClass) throws DataFieldMigrationException {
        this.customDataFieldClass = customDataFieldClass;
        try {
            Type valueType = ((ParameterizedType) customDataFieldClass.getGenericSuperclass()).getActualTypeArguments()[0];
            customDataFieldConstructor = customDataFieldClass.getConstructor(String.class, (Class<?>) ((ParameterizedType) valueType).getRawType(), String.class);
        } catch (ReflectiveOperationException e) {
            throw new DataFieldMigrationException(String.format("Failed to get constructor for metadatatype: %s. This migration is being skipped.", customDataFieldClass.getSimpleName()), e);
        }
    }

    public String getCustomDataFieldName() {
        return customDataFieldClass.getSimpleName();
    }

    protected Class<T> getCustomDataFieldClass() {
        return customDataFieldClass;
    }

    protected Constructor<? extends CustomDataField<?>> getCustomDataFieldConstructor() {
        return customDataFieldConstructor;
    }

    @Nullable
    protected String getLabelOrNull(CustomDataField<?> meta) {
        return meta.hasLabel() ? meta.getLabel() : null;
    }

    public abstract String getName();

    public abstract boolean migrate(TownyObject object) throws DataFieldMigrationException;
}
