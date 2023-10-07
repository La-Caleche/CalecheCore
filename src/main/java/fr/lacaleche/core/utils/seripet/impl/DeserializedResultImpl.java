package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import org.apache.commons.lang3.builder.MultilineRecursiveToStringStyle;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Arrays;
import java.util.stream.Collectors;

public class DeserializedResultImpl<T> implements DeserializedResult<T> {

    private final T object;
    private final boolean success;
    private DeserializationException exception;

    public DeserializedResultImpl(T object) {
        this.object = object;
        this.success = object != null;
    }

    public DeserializedResultImpl(DeserializationException exception) {
        this.object = null;
        this.success = false;
        this.exception = exception;
    }

    @Override
    public T get() {
        return object;
    }

    @Override
    public String asStringTree() {
        return ToStringBuilder.reflectionToString(this.object, new MultilineRecursiveToStringStyle());
    }

    @Override
    public void log() {
        Arrays.stream(this.asStringTree().split("\n")).toList().forEach(Logger::info);
    }

    @Override
    public boolean succeeded() {
        return success;
    }

    @Override
    public boolean failed() {
        return !success;
    }

    @Override
    public DeserializationException getException() {
        return exception;
    }
}
