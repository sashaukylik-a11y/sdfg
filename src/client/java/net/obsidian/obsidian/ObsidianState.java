package net.obsidian.obsidian;

public final class ObsidianState {

	private static volatile boolean seeInvisEnabled     = false;
	private static volatile boolean deleted             = false;

	private static volatile boolean shieldStatusEnabled = true;
	private static volatile boolean durabilityEnabled   = true;
	private static volatile boolean almostAutoExpEnabled = false;

	private ObsidianState() {}

	public static boolean isSeeInvisEnabled() { return !deleted && seeInvisEnabled; }
	public static void setSeeInvisEnabled(boolean v) { if (!deleted) seeInvisEnabled = v; }

	public static boolean isDeleted() { return deleted; }
	public static void delete() {
		deleted = true;
		seeInvisEnabled = false;
		ObsidianLog.clear();
		ObsidianLog.write("See-Invis permanently disabled via X.");
	}

	public static boolean isShieldStatusEnabled() { return shieldStatusEnabled; }
	public static void setShieldStatusEnabled(boolean v) { shieldStatusEnabled = v; }

	public static boolean isDurabilityEnabled() { return durabilityEnabled; }
	public static void setDurabilityEnabled(boolean v) { durabilityEnabled = v; }

	public static boolean isAlmostAutoExpEnabled() { return almostAutoExpEnabled; }
	public static void setAlmostAutoExpEnabled(boolean v) { almostAutoExpEnabled = v; }
}
