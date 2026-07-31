package com.africinvest.erp.agentic.coordinator;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.Hibernate;
import org.springframework.ai.tool.execution.ToolCallResultConverter;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Primary
@Component
public class SafeToolCallResultConverter implements ToolCallResultConverter {

    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;

    public SafeToolCallResultConverter(ObjectMapper objectMapper,
                                       PlatformTransactionManager transactionManager) {
        this.objectMapper = objectMapper;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.transactionTemplate.setReadOnly(true);
    }

    @Override
    public String convert(Object result, Type returnType) {
        try {
            return transactionTemplate.execute(status -> {
                try {
                    initializeDeep(result, new HashSet<>());
                    return objectMapper.writeValueAsString(result);
                } catch (Exception e) {
                    return "{\"error\":\"Serialization failed: " + e.getMessage() + "\"}";
                }
            });
        } catch (Exception e) {
            return "{\"error\":\"Serialization failed: " + e.getMessage() + "\"}";
        }
    }

    private void initializeDeep(Object obj, Set<Integer> visited) {
        if (obj == null) return;
        if (!visited.add(System.identityHashCode(obj))) return;

        Hibernate.initialize(obj);

        if (obj instanceof Iterable<?> iterable) {
            iterable.forEach(i -> initializeDeep(i, visited));
        } else if (obj instanceof Map<?, ?> map) {
            map.keySet().forEach(k -> initializeDeep(k, visited));
            map.values().forEach(v -> initializeDeep(v, visited));
        } else {
            Class<?> clazz = obj.getClass();
            while (clazz != null && clazz != Object.class) {
                for (Field field : clazz.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    if (field.getType().isPrimitive()) continue;
                    if (field.getType().getName().startsWith("java.lang")) continue;
                    if (field.getType().getName().startsWith("java.time")) continue;
                    field.setAccessible(true);
                    try {
                        Object value = field.get(obj);
                        if (value != null) initializeDeep(value, visited);
                    } catch (IllegalAccessException ignored) {}
                }
                clazz = clazz.getSuperclass();
            }
        }
    }
}