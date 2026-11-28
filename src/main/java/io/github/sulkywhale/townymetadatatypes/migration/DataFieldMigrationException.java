package io.github.sulkywhale.townymetadatatypes.migration;

public class DataFieldMigrationException extends Exception {

    public DataFieldMigrationException(Throwable cause) {
        super(cause);
    }

    public DataFieldMigrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
