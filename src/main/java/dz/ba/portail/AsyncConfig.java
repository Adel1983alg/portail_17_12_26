package dz.ba.portail;

import java.util.Map;
//import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
@EnableRetry
public class AsyncConfig implements AsyncConfigurer{
    @Bean(name = "uploadExecutor")
    public ThreadPoolTaskExecutor uploadExecutor() { // removed 03/06/26 Executor uploadExecutor() {
        ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
        exec.setCorePoolSize(4);
        exec.setMaxPoolSize(8);
        exec.setQueueCapacity(50);
        exec.setThreadNamePrefix("UploadExec-");
        
        exec.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
       // exec.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        
     // CHANGED: was CallerRunsPolicy — that blocks the JSF HTTP thread itself
        // DiscardOldestPolicy drops the oldest queued mail if queue is still full
        // The email is logged as ERROR → user sees the warning in growl
       // exec.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
        
               
     // Propagate MDC added 12/10/25 
        exec.setTaskDecorator(runnable -> {
            Map<String, String> contextMap = MDC.getCopyOfContextMap();
            return () -> {
                if (contextMap != null) MDC.setContextMap(contextMap);
                try { runnable.run(); }
                finally { MDC.clear(); }
            };
        });

        exec.initialize();
        return exec;
    }
    
 //  Nouveau bean dédié mail — léger, 2 threads suffisent
    @Bean(name = "mailExecutor")
    public ThreadPoolTaskExecutor mailExecutor() { // removed 03/06/26 Executor mailExecutor() {
        ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
        exec.setCorePoolSize(2);
        exec.setMaxPoolSize(4);
        exec.setQueueCapacity(50);  // was 20  or 100
        exec.setThreadNamePrefix("MailExec-");
        // ✅ CallerRunsPolicy — si le pool est saturé, le thread JSF envoie lui-même
        // plutôt que de perdre le mail silencieusement
        
        // removed 03/06/26 exec.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        exec.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());  // added 03/06/26 
        
        // CHANGED: was CallerRunsPolicy — that blocks the JSF HTTP thread itself
           // DiscardOldestPolicy drops the oldest queued mail if queue is still full
           // The email is logged as ERROR → user sees the warning in growl
          // exec.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
        
        //exec.setKeepAliveSeconds(120);
        //exec.setAllowCoreThreadTimeOut(true);
        
        
        exec.setTaskDecorator(runnable -> {
            Map<String, String> contextMap = MDC.getCopyOfContextMap();
            return () -> {
                if (contextMap != null) MDC.setContextMap(contextMap);
                try { runnable.run(); }
                finally { MDC.clear(); }
            };
        });
        exec.initialize();
        return exec;
    }
    
 //  Optional but very useful to see real async errors
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (throwable, method, params) ->
                LoggerFactory.getLogger(method.getDeclaringClass())
                        .error("Async method {} threw an exception", method.getName(), throwable);
    }
}

