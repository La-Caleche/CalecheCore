package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import fr.lacaleche.core.utils.seripet.typesconverter.TypeConverterFactory;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;
import org.joor.Reflect;

import java.util.UUID;

public class SqlStrategy extends AbstractStrategy<BaseJsonNode, SqlModel> {

    @Override
    public boolean supports(Class<?> clazz) {
        return SqlModel.class.isAssignableFrom(clazz);
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        node.set(field, this.getStrategyFactory().getDefaultStrategy().serialize(value));
    }

    @Override
    public BaseJsonNode serialize(Object value) {
        return this.getStrategyFactory().getDefaultStrategy().serialize(value);
    }

    @Override
    public void insert(Object value, ArrayNode node) {

    }

    @Override
    public SqlModel deserialize(JsonNode jsonNode) {
        if (!jsonNode.has("id")) return null;

        try {
            Class<SqlModel> valueType = (Class<SqlModel>) this.getStrategyFactory().getClass(jsonNode.get("__class").asText());
            int id = jsonNode.get("id").asInt();
            return new ModelFilter<SqlModel>().model(valueType).cache(model1 -> model1.getId() == id).sql(sqlBuilder -> sqlBuilder.where(new Where("id", id))).getOne();
        } catch (ClassNotFoundException exception) {
            Seripet.debug(Source.at("SqlStrategy"), "Their is no class for the map key or value : %s", exception.getMessage());
        }

        return null;
    }
}
