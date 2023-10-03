package fr.lacaleche.core.utils.seripet.typesconverter;

import fr.lacaleche.core.utils.seripet.typesconverter.converters.BooleanConverter;
import fr.lacaleche.core.utils.seripet.typesconverter.converters.DoubleConverter;
import fr.lacaleche.core.utils.seripet.typesconverter.converters.IntegerConverter;
import fr.lacaleche.core.utils.seripet.typesconverter.converters.StringConverter;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;

import java.util.HashMap;
import java.util.Map;

public class TypeConverterFactory {

    private final Map<Class<?>, TypeConverter<?>> converters = new HashMap<>();

    public TypeConverterFactory() {
        converters.put(Boolean.class, new BooleanConverter());
        converters.put(Double.class, new DoubleConverter());
        converters.put(Integer.class, new IntegerConverter());
        converters.put(String.class, new StringConverter());
    }

    public <T> TypeConverter<T> getConverter(Class<T> clazz) {
        return (TypeConverter<T>) converters.get(clazz);
    }

}
