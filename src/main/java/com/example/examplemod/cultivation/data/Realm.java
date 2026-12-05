package com.example.examplemod.cultivation.data;

public enum Realm {
    MORTAL("mortal", 0),
    QI_CONDENSATION("qi_condensation", 1),
    FOUNDATION_ESTABLISHMENT("foundation_establishment", 2),
    CORE_FORMATION("core_formation", 3),
    NASCENT_SOUL("nascent_soul", 4),
    SPIRIT_SEVERING("spirit_severing", 5),
    DAO_SEEKING("dao_seeking", 6),
    IMMORTAL_ASCENSION("immortal_ascension", 7);

    private final String id;
    private final int tier;

    Realm(String id, int tier) {
        this.id = id;
        this.tier = tier;
    }

    public String getId() {
        return id;
    }

    public int getTier() {
        return tier;
    }

    public static Realm byId(String id) {
        if (id == null) {
            return MORTAL;
        }
        for (Realm realm : values()) {
            if (realm.id.equals(id)) {
                return realm;
            }
        }
        return MORTAL;
    }
}