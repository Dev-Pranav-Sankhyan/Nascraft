package com.artemis.nations.nation;

import java.util.UUID;

public final class Nation {
    private final UUID id;
    private final String name;
    private final int color;
    private final int level;
    private final UUID member;

    public Nation(UUID id, String name, int color, int level, UUID member) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.level = level;
        this.member = member;
    }

    public UUID id() { return id; }
    public String name() { return name; }
    public int color() { return color; }
    public int level() { return level; }
    public boolean isMember(UUID uuid) { return member != null && member.equals(uuid); }
}
