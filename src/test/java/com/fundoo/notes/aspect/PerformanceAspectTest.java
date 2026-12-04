package com.fundoo.notes.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Class Name  : PerformanceAspectTest
 * Description : Tests PerformanceAspect execution timing advice,
 *               return value propagation, and exception handling.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class PerformanceAspectTest {

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private Signature signature;

    private final PerformanceAspect performanceAspect = new PerformanceAspect();

    @Test
    void shouldProceedAndReturnTargetResult() throws Throwable {
        when(joinPoint.proceed()).thenReturn("expected-result");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("UserServiceImpl.login(..)");

        Object result = performanceAspect.measureExecutionTime(joinPoint);

        assertEquals("expected-result", result);
        verify(joinPoint).proceed();
        verify(joinPoint).getSignature();
        verify(signature).toShortString();
    }

    @Test
    void shouldHandleNullReturnValueFromProceed() throws Throwable {
        when(joinPoint.proceed()).thenReturn(null);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("LabelServiceImpl.deleteLabel(..)");

        Object result = performanceAspect.measureExecutionTime(joinPoint);

        assertNull(result);
        verify(joinPoint).proceed();
        verify(signature).toShortString();
    }

    @Test
    void shouldRethrowExceptionAndStillLogExecutionTime() throws Throwable {
        RuntimeException failure = new RuntimeException("Service failure");
        when(joinPoint.proceed()).thenThrow(failure);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("NoteServiceImpl.updateNote(..)");

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> performanceAspect.measureExecutionTime(joinPoint)
        );

        assertSame(failure, thrown);
        verify(joinPoint).proceed();
        verify(joinPoint).getSignature();
        verify(signature).toShortString();
    }

    @Test
    void shouldDeclareAspectComponentAndAroundPointcut() throws NoSuchMethodException {
        assertTrue(PerformanceAspect.class.isAnnotationPresent(Aspect.class));
        assertTrue(PerformanceAspect.class.isAnnotationPresent(Component.class));

        Method aroundMethod = PerformanceAspect.class.getMethod(
                "measureExecutionTime", ProceedingJoinPoint.class);
        Around around = aroundMethod.getAnnotation(Around.class);
        assertNotNull(around);
        assertEquals("execution(* com.fundoo.notes.service..*(..))", around.value());
    }
}
