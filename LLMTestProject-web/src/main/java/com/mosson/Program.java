package com.mosson;

import com.mosson.repository.Repository;
import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jooq.impl.DSL;

@QuarkusMain()
public class Program implements QuarkusApplication {
    private final String dbUrl;

    private final String dbUsername;

    private final String dbPassword;

    public Program(@ConfigProperty(name = "mossontheree.db.url") String dbUrl,
                   @ConfigProperty(name = "mossontheree.db.username") String dbUsername,
                   @ConfigProperty(name = "mossontheree.db.password") String dbPassword) {
        this.dbUrl = dbUrl;
        this.dbUsername = dbUsername;
        this.dbPassword = dbPassword;
    }

    static void main(String[] args) {
        Quarkus.run(Program.class);
    }

    @Override
    public int run(String... args) {
        Repository.init(() -> DSL.using(dbUrl, dbUsername, dbPassword));
        Quarkus.waitForExit();
        return 0;
    }
}
