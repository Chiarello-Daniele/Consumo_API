import java.util.List;

public record Pokemon(int id, String name, List<Type> types) {

    public String type1() {
        return types.get(0).type().name();
    }

    public String type2() {
        return types.size() > 1 ? types.get(1).type().name() : null;
    }

    public static Pokemon fromDb(int id, String name, String type1, String type2) {
        List<Type> types = (type2 == null)
                ? List.of(new Type(new TypeInfo(type1)))
                : List.of(new Type(new TypeInfo(type1)), new Type(new TypeInfo(type2)));
        return new Pokemon(id, name, types);
    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " | Tipo 1: " + type1()
                + (type2() != null ? " | Tipo 2: " + type2() : "");
    }
}
