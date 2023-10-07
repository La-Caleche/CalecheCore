package fr.lacaleche.core.utils.seripet.interfaces;

import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.seripet.exceptions.SerializationException;

public interface ISerializer {

    ObjectNode processObject(Object object) throws SerializationException;

    SerializedResult serialize(Object object);

}
