package io.github.sulkywhale.townymetadatatypes.migration.types;

import com.palmergames.bukkit.towny.object.TownyObject;
import com.palmergames.bukkit.towny.object.metadata.CustomDataField;
import io.github.sulkywhale.townymetadatatypes.migration.DataFieldMigrationException;

public class DataFieldKeyMigration<T extends CustomDataField<?>> extends DataFieldMigration<T> {

    private final String oldKey;
    private final String newKey;

    public DataFieldKeyMigration(Class<T> customDataFieldClass, String oldKey, String newKey) throws DataFieldMigrationException {
        super(customDataFieldClass);
        this.oldKey = oldKey;
        this.newKey = newKey;
    }

    @Override
    public String getName() {
        return "key";
    }

    @Override
    public boolean migrate(TownyObject object) throws DataFieldMigrationException {
        try {
            if (!object.hasMeta(oldKey, getCustomDataFieldClass()))
                return false;

            T meta = object.getMetadata(oldKey, getCustomDataFieldClass());
            object.removeMetaData(oldKey);
            T customDataField = (T) getCustomDataFieldConstructor().newInstance(newKey, meta.getValue(), getLabelOrNull(meta));
            object.addMetaData(customDataField);
            return true;
        } catch (ReflectiveOperationException e) {
            throw new DataFieldMigrationException(e);
        }
    }
}
