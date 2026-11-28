package io.github.sulkywhale.townymetadatatypes.migration.types;

import com.palmergames.bukkit.towny.object.TownyObject;
import com.palmergames.bukkit.towny.object.metadata.CustomDataField;
import io.github.sulkywhale.townymetadatatypes.migration.DataFieldMigrationException;

import java.util.function.Predicate;
import java.util.function.UnaryOperator;

public class DataFieldValueMigration<T extends CustomDataField<R>, R> extends DataFieldMigration<T> {

    private final String key;
    private final UnaryOperator<R> transformation;
    private final Predicate<R> matchCriteria;

    public DataFieldValueMigration(Class<T> customDataFieldClass, String key, UnaryOperator<R> transformation, Predicate<R> matchCriteria) throws DataFieldMigrationException {
        super(customDataFieldClass);
        this.key = key;
        this.transformation = transformation;
        this.matchCriteria = matchCriteria;
    }

    @Override
    public String getName() {
        return "value";
    }

    @Override
    public boolean migrate(TownyObject object) throws DataFieldMigrationException {
        try {
            if (!object.hasMeta(key, getCustomDataFieldClass()))
                return false;

            T meta = object.getMetadata(key, getCustomDataFieldClass());
            if (!matchCriteria.test(meta.getValue()))
                return false;

            T customDataField = (T) getCustomDataFieldConstructor().newInstance(key, transformation.apply(meta.getValue()), getLabelOrNull(meta));
            object.addMetaData(customDataField);
            return true;
        } catch (ReflectiveOperationException e) {
            throw new DataFieldMigrationException(e);
        }
    }
}
