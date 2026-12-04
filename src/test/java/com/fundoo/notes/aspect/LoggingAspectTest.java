package com.fundoo.notes.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Class Name  : LoggingAspectTest
 * Description : Tests LoggingAspect before/after advice execution
 *               and AOP pointcut annotations.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class LoggingAspectTest {

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private Signature signature;

    private final LoggingAspect loggingAspect = new LoggingAspect();

    @Test
    void shouldLogBeforeServiceMethodExecution() {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("NoteServiceImpl.createNote(..)");

        assertDoesNotThrow(() -> loggingAspect.logBeforeMethod(joinPoint));

        verify(joinPoint).getSignature();
        verify(signature).toShortString();
    }

    @Test
    void shouldLogAfterServiceMethodExecution() {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("NoteServiceImpl.getAllNotes(..)");

        assertDoesNotThrow(() -> loggingAspect.logAfterMethod(joinPoint));

        verify(joinPoint).getSignature();
        verify(signature).toShortString();
    }

    @Test
    void shouldDeclareAspectComponentAndPointcutAnnotations() throws NoSuchMethodException {
        assertTrue(LoggingAspect.class.isAnnotationPresent(Aspect.class));
        assertTrue(LoggingAspect.class.isAnnotationPresent(Component.class));

        Method beforeMethod = LoggingAspect.class.getMethod("logBeforeMethod", JoinPoint.class);
        Before before = beforeMethod.getAnnotation(Before.class);
        assertNotNull(before);
        assertEquals("execution(* com.fundoo.notes.service..*(..))", before.value());

        Method afterMethod = LoggingAspect.class.getMethod("logAfterMethod", JoinPoint.class);
        After after = afterMethod.getAnnotation(After.class);
        assertNotNull(after);
        assertEquals("execution(* com.fundoo.notes.service..*(..))", after.value());
    }
}
