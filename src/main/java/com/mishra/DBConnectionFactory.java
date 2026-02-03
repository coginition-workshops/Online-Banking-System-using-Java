package com.mishra;

import java.sql.Connection;
import java.util.function.Supplier;

public class DBConnectionFactory {
    
    private static Supplier<DBConnection> factory = DBConnection::new;
    
    public static DBConnection createConnection() {
        return factory.get();
    }
    
    public static void setFactory(Supplier<DBConnection> newFactory) {
        factory = newFactory;
    }
    
    public static void resetFactory() {
        factory = DBConnection::new;
    }
}
