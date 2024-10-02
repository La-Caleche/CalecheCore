package fr.lacaleche.core;

import fr.lacaleche.core.utils.DebugFlag;
import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;

import java.util.*;

public class TestSerializer {

    public static void main(String[] args) {
        Core.get().conf().setDebugEnabled(true);
        Core.get().conf().setDebugFlag(DebugFlag.SERIPET, true);
        TestClass testClass = new TestClass("Hello World", 42, 3.14, true);

        SerializedResult serializedResult = CoreSerializer.get().serialize(testClass);
        if (serializedResult.failed()) {
            Logger.catchThrowable("Serialization failed", serializedResult.getException());
            return;
        }
        serializedResult.log();

        DeserializedResult<TestClass> deserializedResult = CoreSerializer.get().deserialize(serializedResult.get());
        if (deserializedResult.failed()) {
            Logger.catchThrowable("Deserialization failed", deserializedResult.getException());
            return;
        }

        Logger.info("====================================");
        deserializedResult.log();
    }

    @Serializer(variables = {"text", "uuid", "objectList", "stringObject", "i", "d", "b", "map", "classB", "classC", "classD"})
    private static class TestClass {

        private String text;
        private final UUID uuid;
        private int i;
        private double d;
        private boolean b;

        private Object objectList;
        private Object stringObject;

        private Map<String, Integer> map;

        private ClassB classB;
        private ClassC classC;
        private ClassD classD;

        public TestClass(String text, int i, double d, boolean b) {
            this.text = text;
            this.uuid = UUID.randomUUID();
            this.i = i;
            this.d = d;
            this.b = b;

            this.objectList = new ArrayList<>();
            ((List<Object>) this.objectList).add(new Token(8, false));
            ((List<Object>) this.objectList).add(new Token(8, false));
            ((List<Object>) this.objectList).add(new Token(8, false));

            this.stringObject = "This is a string as an object";

            this.map = new HashMap<>();
            this.map.put("i", this.i);
            this.map.put("i*2", this.i * 2);
            this.map.put("i*5", this.i * 5);

            this.classB = new ClassB(this.text + " " + this.i + " " + this.d + " " + this.b, TestEnum.TEST_3);
            this.classC = new ClassC(42, "This is a test");

            this.classD = new ClassD();
        }

    }

    @Serializer(variables = {"text", "subText", "token", "testEnum", "list", "stringList"})
    private static class ClassB {

        public String text;
        public String subText;
        public Token token;
        public TestEnum testEnum;

        public List<Integer> list;
        public List<String> stringList;

        public ClassB(String text, TestEnum testEnum) {
            this.list = new ArrayList<>();
            this.stringList = new ArrayList<>();
            this.text = text;
            this.subText = this.text.chars().map(c -> c == ' ' ? ' ' : '*').collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
            this.token = new Token(8, false);
            this.testEnum = testEnum;

            this.list.add(1);
            this.list.add(21);
            this.list.add(42);

            for (int i = 0; i < 10; i++) {
                this.stringList.add(new Token(8, false).getToken());
            }
        }

        public String token() {
            return token.getToken();
        }

        public String getText() {
            return text;
        }

        public String getSubText() {
            return subText;
        }

    }

    @Serializer(variables = {"i", "randomText"})
    private static class ClassC extends ClassB {

        public int i;

        public ClassC(int i, String text) {
            super(text, TestEnum.TEST_2);
            this.i = i;
        }

        public String randomText() {
            return new Token(8, false).getToken();
        }

    }

    @Serializer(variables = {"classE", "i"})
    private static class ClassD {
        private ClassE classE;
        private int i;

        public ClassD() {
            this.i = 42;
            this.classE = new ClassE(this);
        }
    }

    @Serializer(variables = {"classD.i"})
    private static class ClassE {
        private ClassD classD;

        public ClassE(ClassD classD) {
            this.classD = classD;
        }
    }

    private enum TestEnum {

        TEST_1("Test 1"),
        TEST_2("Test 2"),
        TEST_3("Test 3");

        private final String text;

        TestEnum(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }

    }

}
