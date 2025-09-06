package com.pala.micronaut_lambda_demo.function;

import io.micronaut.context.ApplicationContext;
import io.micronaut.context.env.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base class for Micronaut Lambda functions with proper DI support
 * This approach avoids the initialization loops of MicronautRequestHandler
 */
public abstract class MicronautLambdaHandler {
    
    private static final Logger LOG = LoggerFactory.getLogger(MicronautLambdaHandler.class);
    
    private static volatile ApplicationContext applicationContext;
    private static final Object LOCK = new Object();
    
    /**
     * Get or create the Micronaut ApplicationContext
     * Uses double-checked locking for thread safety and performance
     */
    protected static ApplicationContext getApplicationContext() {
        if (applicationContext == null) {
            synchronized (LOCK) {
                if (applicationContext == null) {
                    LOG.info("Initializing Micronaut ApplicationContext for Lambda functions");
                    long startTime = System.currentTimeMillis();
                    
                    try {
                        applicationContext = ApplicationContext.builder(Environment.FUNCTION)
                            .deduceEnvironment(false)
                            .start();
                        
                        long initTime = System.currentTimeMillis() - startTime;
                        LOG.info("Micronaut ApplicationContext initialized successfully in {}ms", initTime);
                        
                    } catch (Exception e) {
                        LOG.error("Failed to initialize Micronaut ApplicationContext", e);
                        throw new RuntimeException("Failed to initialize Micronaut ApplicationContext", e);
                    }
                }
            }
        }
        return applicationContext;
    }
    
    /**
     * Get a bean from the ApplicationContext
     */
    protected <T> T getBean(Class<T> beanType) {
        return getApplicationContext().getBean(beanType);
    }
    

    
    /**
     * Shutdown hook for cleanup (optional)
     */
    protected static void shutdown() {
        if (applicationContext != null) {
            synchronized (LOCK) {
                if (applicationContext != null) {
                    LOG.info("Shutting down Micronaut ApplicationContext");
                    applicationContext.close();
                    applicationContext = null;
                }
            }
        }
    }
}
