package com.svi.config;

import javax.inject.Inject;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {
    @Inject
    private AppConfig appConfig;

    @Inject
    private StorageInitializer storageInitializer;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        appConfig.init(event.getServletContext());
        storageInitializer.init(appConfig.getRecordConfig(), event.getServletContext());
    }
}
