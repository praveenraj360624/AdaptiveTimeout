package com.example.adaptivetimeout.aspect;

import com.example.adaptivetimeout.annotation.AdaptiveTimeout;
import com.example.adaptivetimeout.config.AdaptiveTimeoutRegistry;
import com.example.adaptivetimeout.context.TimeoutContext;
import com.example.adaptivetimeout.exception.ServerTookLongToProcessException;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import java.util.concurrent.*;

@Aspect
@Component
@RequiredArgsConstructor
public class AdaptiveTimeoutAspect {

    private final AdaptiveTimeoutRegistry registry;

    @Around("@annotation(adaptiveTimeout)")
    public Object enforceAdaptiveTimeout(ProceedingJoinPoint pjp, AdaptiveTimeout adaptiveTimeout) throws Throwable {

        var profile = registry.getProfile(adaptiveTimeout.qualifier());
        if (profile == null)
            throw new IllegalArgumentException("No adaptive timeout profile found for " + adaptiveTimeout.qualifier());

        TimeoutContext.start(profile.getOverallBudgetMillis(), profile.getMinThresholdMillis());
        TimeoutContext context = TimeoutContext.current();

        if (context.cannotProceed()) {
            throw new ServerTookLongToProcessException(adaptiveTimeout.message());
        }

        Object result = pjp.proceed();
        long remaining = context.remainingMillis();

        if (result instanceof Mono<?> mono) {
            return mono
                    .timeout(java.time.Duration.ofMillis(remaining))
                    .onErrorMap(TimeoutException.class,
                            ex -> new ServerTookLongToProcessException(adaptiveTimeout.message()));
        } else if (result instanceof CompletableFuture<?> future) {
            CompletableFuture<Object> wrapped = new CompletableFuture<>();
            CompletableFuture.runAsync(() -> {
                try {
                    wrapped.complete(future.get(remaining, TimeUnit.MILLISECONDS));
                } catch (TimeoutException e) {
                    wrapped.completeExceptionally(
                            new ServerTookLongToProcessException(adaptiveTimeout.message()));
                } catch (Exception e) {
                    wrapped.completeExceptionally(e);
                }
            });
            return wrapped;
        }

        return result;
    }
}