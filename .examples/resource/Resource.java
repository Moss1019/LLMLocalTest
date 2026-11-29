package com.mosson.rest.resource;

import com.mosson.rest.result.RestResult;
import com.mosson.core.result.OpResult;
import com.mosson.logging.logger.Logger;
import org.eclipse.microprofile.config.ConfigProvider;

import java.util.Optional;

public class Resource {
    protected static Logger logger = null;

    public Resource() {
        if(logger == null) {
            logger = new Logger(ConfigProvider.getConfig().getValue("mosson.artemis.url", String.class),
                    Optional.of(ConfigProvider.getConfig().getValue("mosson.app.name", String.class)).orElse("UNKNOWN APP"),
                    getClass().getName());
        }
    }

    protected <T> RestResult<T> extract(OpResult<T> res) {
        if(res.isValid()) {
            return RestResult.success(res.getContent());
        }
        logger.error(res.getErrorMessage());
        return RestResult.failed(res.getErrorMessage());
    }
}
