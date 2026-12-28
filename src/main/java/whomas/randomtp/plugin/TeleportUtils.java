package whomas.randomtp.plugin;

import net.kyori.adventure.text.BlockNBTComponent;
import org.bukkit.Location;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import org.bukkit.entity.Player;

import java.util.HashSet;

import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.IntStream;

public class TeleportUtils {

	static TeleportMe configGetter;

	private static final Random random = new Random();

	public static void init(TeleportMe plugin) {

		configGetter = plugin;

	}

	// List of all the unsafe blocks

	public static HashSet<Material> bad_blocks = new HashSet<>();

	static {

		bad_blocks.add(Material.LAVA);

		bad_blocks.add(Material.FIRE);

		bad_blocks.add(Material.CACTUS);
		
		bad_blocks.add(Material.BEDROCK);
		
		bad_blocks.add(Material.MAGMA_BLOCK);

		bad_blocks.add(Material.WATER);

		bad_blocks.add(Material.SWEET_BERRY_BUSH);

		bad_blocks.add(Material.POWDER_SNOW);

	}

	public static Location generateLocation(Player player) {

		// Generate Random Location

		var world = player.getWorld().getEnvironment();

		int x = 0;

		int z = 0;

		int worlddist = Math.abs(configGetter.getConfig().getInt("WorldDistance", 25000));

		int helldist = Math.abs(configGetter.getConfig().getInt("NetherDistance", 5000));

		int enddist = Math.max(1,Math.abs(configGetter.getConfig().getInt("EndDistance", 5000)));

		if(world.equals(World.Environment.NORMAL)) {
			if (configGetter.getConfig().getBoolean("CustomDistance")) { // If they want to limit the distance

				x = random.nextInt(-worlddist, worlddist + 1);

				z = random.nextInt(-worlddist, worlddist + 1);

			} else if (!configGetter.getConfig().getBoolean("CustomDistance")) { // If they dont

				x = random.nextInt(-25000,25000); // 25000 is default

				z = random.nextInt(-25000,25000);

			}
		}

		if(world.equals(World.Environment.NETHER)) {
			if (configGetter.getConfig().getBoolean("CustomDistance")) { // If they want to limit the distance

				x = random.nextInt(-helldist, helldist + 1);

				z = random.nextInt(-helldist, helldist + 1);

			} else if (!configGetter.getConfig().getBoolean("CustomDistance")) {

				x = random.nextInt(-5000,5000);

				z = random.nextInt(-5000,5000);

			}

		}

		if(world.equals(World.Environment.THE_END)) {
			if (configGetter.getConfig().getBoolean("CustomDistance")) { // If they want to limit the distance

				x = random.nextInt(enddist);

				z = random.nextInt(enddist);


			} else if (!configGetter.getConfig().getBoolean("CustomDistance")) {

				x = random.nextInt(2001, 4005);

				z = random.nextInt(2001, 4005);

			}
			if (random.nextBoolean()) {
				x = -x;
			}
			if (random.nextBoolean()) {
				z = -z;
			}


		}

		Location randomLocation = new Location(player.getWorld(), x + 0.5, 0, z + 0.5);

		return randomLocation;

	}

	private static Location stitchLocation(Player player, Location randomLocation) {

		var world = player.getWorld().getEnvironment();
		int y = 0;
		int x = randomLocation.blockX();
		int z = randomLocation.blockZ();

		if (world.equals(World.Environment.NORMAL) && !configGetter.getConfig().getBoolean("DeepRTP")|| (world.equals(World.Environment.THE_END))) {
			y = Objects.requireNonNull(randomLocation.getWorld()).getHighestBlockYAt(randomLocation);
		}
		if (world.equals(World.Environment.NORMAL) && configGetter.getConfig().getBoolean("DeepRTP")) {
			int surfaceY = player.getWorld().getHighestBlockYAt(randomLocation);
			return checkVerticalSlice(player, x, z, random.nextInt(-58, Math.max(-57,surfaceY+2)), player.getWorld().getMaxHeight());
		}
		if (world.equals(World.Environment.NETHER)) {
			return checkVerticalSlice(player, x, z, 32, 121);
		}

		randomLocation.setY(y+1);

		return randomLocation;
	}

	private static Location checkVerticalSlice(Player player, int x, int z, int minY, int maxY) {

		for (int checkY = minY; checkY < maxY; checkY++) {
			Location randomLocation = new Location(player.getWorld(), x + 0.5, checkY, z + 0.5);
			if (isLocationSafe(randomLocation)) {
				return randomLocation;
			}
		}

        return null;
    }

	public static void findSafeLocation(Player player, Consumer<Location> callback) {

		tryFindLocation(player, 10, callback);

	}

	public static void tryFindLocation(Player player, int attemptsLeft, Consumer<Location> callback) {
		if (attemptsLeft <= 0) {
			callback.accept(null);
			return;
		}
		Location xzlocation = generateLocation(player);
		player.getWorld().getChunkAtAsync(xzlocation, chunk -> {
			Location finalLocation = stitchLocation(player, xzlocation);
			if (finalLocation != null && isLocationSafe(finalLocation)) {
				callback.accept(finalLocation);
				return;
			}
			else  {
				tryFindLocation(player, attemptsLeft - 1, callback);
				return;
			}

		} );
	}

	public static boolean isLocationSafe(Location location) {

		int x = location.getBlockX();

		int y = location.getBlockY();

		int z = location.getBlockZ();

		// Get instances of the blocks around where the player would spawn

		Block block = Objects.requireNonNull(location.getWorld()).getBlockAt(x, y, z);

		Block below = location.getWorld().getBlockAt(x, y - 1, z);

		Block above = location.getWorld().getBlockAt(x, y + 1, z);

		// Check to see if the surroundings are safe or not

		return !(bad_blocks.contains(below.getType())) && below.getType().isSolid() && !(block.getType().isSolid()) && !(bad_blocks.contains(block.getType())) && !(above.getType().isSolid()) && !(bad_blocks.contains(above.getType()));

	}

}