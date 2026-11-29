package com.mosson;

public class Program {
    static void main(String[] args) {
        var dbHost = "localhost";
        var database = "budget_db";
        var user = "postgres";
        var password = "secret123!";
        var projectName = "budgethelper";
        var targetDirectory = String.format("%s/LLMTestProject-db/src/main/java", System.getProperty("user.dir"));

        var generator = new CodeGenerator(dbHost,
                database,
                user,
                password,
                targetDirectory,
                projectName,
                (ex) -> {
                    System.out.println(ex.getMessage());
                });
        generator.generate();
    }
}
