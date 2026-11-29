package com.mosson.db.repository;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.function.Supplier;

import org.jooq.CloseableDSLContext;

public abstract class Repository {
    private static Supplier<CloseableDSLContext> dslSupplier;

    private static boolean initCalled = false;

    private static LocalTime currentTime = LocalTime.now(ZoneOffset.UTC);

    protected CloseableDSLContext ctx;

    private boolean isConnected;

    private boolean inError;

    private String error;

    public static void init(Supplier<CloseableDSLContext> dslSupplier) {
        initCalled = true;
        Repository.dslSupplier =  dslSupplier;
    }

    public boolean isInError() {
        return inError;
    }

    public String getError() {
        return error;
    }

    protected boolean connect() {
        while(!initCalled) {
            var now = LocalTime.now(ZoneOffset.UTC);
            var timeElapsed = currentTime.until(now, ChronoUnit.SECONDS);
            if(timeElapsed > 10) {
                inError = true;
                error = "Waiting too long for context to be set";
                return false;
            } else {
                try {
                    Thread.sleep(100);
                } catch (Exception ignored) {

                }
            }
        }
        if(dslSupplier == null) {
            isConnected = false;
            inError = true;
            error = "DSL Context provider not set";
            return false;
        }
        if(!isConnected && ctx != null) {
            ctx.close();
            ctx = null;
        }
        if(ctx == null) {
            try {
                ctx = dslSupplier.get();
            } catch (Exception ex) {
                isConnected = false;
                inError = true;
                error = "Could not create ctx: " + ex.getMessage();
                return false;
            }
        }
        var pingRes = ctx
                .selectOne()
                .fetch();
        if(pingRes.size() != 1) {
            isConnected = false;
            inError = true;
            error = "Could not ping database";
            return false;
        }
        isConnected = true;
        inError = false;
        return true;
    }
}
