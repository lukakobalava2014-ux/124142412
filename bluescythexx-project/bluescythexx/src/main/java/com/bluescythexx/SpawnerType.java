package com.bluescythexx;

public enum SpawnerType {
	BLAZE("minecraft:blaze", "Blaze", 1.00f, 0.60f, 0.10f, 0xFFFF9A1A),
	ZOMBIE("minecraft:zombie", "Zombie", 0.20f, 0.90f, 0.30f, 0xFF33E64D),
	SKELETON("minecraft:skeleton", "Skeleton", 0.85f, 0.85f, 0.95f, 0xFFD9D9F2),
	SILVERFISH("minecraft:silverfish", "Silverfish", 0.55f, 0.65f, 0.80f, 0xFF8CA6CC),
	SPIDER("minecraft:spider", "Spider", 0.85f, 0.15f, 0.15f, 0xFFD92626),
	CAVE_SPIDER("minecraft:cave_spider", "Cave Spider", 0.10f, 0.80f, 0.80f, 0xFF1ACCCC);

	public final String entityId;
	public final String label;
	public final float r;
	public final float g;
	public final float b;
	public final int argb;
	public boolean enabled = true;

	SpawnerType(String entityId, String label, float r, float g, float b, int argb) {
		this.entityId = entityId;
		this.label = label;
		this.r = r;
		this.g = g;
		this.b = b;
		this.argb = argb;
	}

	public static SpawnerType fromEntityId(String id) {
		String normalized = id.contains(":") ? id : "minecraft:" + id;
		for (SpawnerType type : values()) {
			if (type.entityId.equals(normalized)) {
				return type;
			}
		}
		return null;
	}
}
