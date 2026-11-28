package com.mosson;

import org.jooq.codegen.GenerationTool;
import org.jooq.meta.jaxb.*;

import java.util.function.Consumer;

public class CodeGenerator {
    private final String dbHost;

    private final String database;

    private final String user;

    private final String password;

    private final String targetDirectory;

    private final String projectName;

    private final Consumer<Exception> errorHandler;

    public CodeGenerator(String dbHost,
                         String database,
                         String user,
                         String password,
                         String targetDirectory,
                         String projectName,
                         Consumer<Exception> errorHandler) {
        this.dbHost = dbHost;
        this.database = database;
        this.user = user;
        this.password = password;
        this.targetDirectory = targetDirectory;
        this.projectName = projectName;
        this.errorHandler = errorHandler;
    }

    public void generate() {
        var jdbc = new Jdbc();
        var connection = String.format("jdbc:postgresql://%s:5432/%s", dbHost, database);
        jdbc
                .withDriver("org.postgresql.Driver")
                .withUser(user)
                .withPassword(password)
                .withUrl(connection);

        var generator = new Generator();
        generator
                .withTarget(new Target()
                        .withPackageName(String.format("com.mosson.%s.database", projectName))
                        .withDirectory(targetDirectory))
                .withDatabase(new Database()
                        .withIncludes(".*")
                        .withName("org.jooq.meta.postgres.PostgresDatabase")
                        .withInputSchema("public"))
                .withGenerate(new Generate()
                        .withDaos(false)
                        .withPojos(false))
                .withStrategy(new Strategy()
                        .withName("com.mosson.NamingStrategy"));

        var config = new Configuration();
        config
                .withJdbc(jdbc)
                .withGenerator(generator);
        try {
            GenerationTool.generate(config);
        } catch (Exception ex) {
            errorHandler.accept(ex);
        }
    }
}

