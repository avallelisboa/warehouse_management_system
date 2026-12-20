package com.wms.configuration;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import com.wms.dataaccess.DataAccessFactory;

@Component
public final class PersistenceShutdownCoordinator implements DisposableBean {
    @Override
    public void destroy() {
        if (isInitialized()) {
            DataAccessFactory.getInstance().shutdown();
        }
    }

    private boolean isInitialized() {
        try {
            DataAccessFactory.getInstance();
            return true;
        } catch (IllegalStateException notInitialized) {
            return false;
        }
    }
}
