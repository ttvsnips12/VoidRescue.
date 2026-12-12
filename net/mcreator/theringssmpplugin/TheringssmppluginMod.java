package net.mcreator.theringssmpplugin;

import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Axis;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Difficulty;
import org.bukkit.DyeColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameEvent;
import org.bukkit.GameMode;
import org.bukkit.Input;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.Particle.DustOptions;
import org.bukkit.Particle.DustTransition;
import org.bukkit.World.Environment;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BrewingStand;
import org.bukkit.block.Furnace;
import org.bukkit.block.Sign;
import org.bukkit.block.TileState;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.FaceAttachable;
import org.bukkit.block.data.Levelled;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Bisected.Half;
import org.bukkit.block.data.type.Barrel;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Allay;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Trident;
import org.bukkit.entity.Villager;
import org.bukkit.entity.WindCharge;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.Display.Brightness;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.FluidLevelChangeEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.block.BlockIgniteEvent.IgniteCause;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceStartSmeltEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.world.GenericGameEvent;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.RecipeChoice.ExactChoice;
import org.bukkit.inventory.RecipeChoice.MaterialChoice;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.scoreboard.Team.Option;
import org.bukkit.scoreboard.Team.OptionStatus;
import org.bukkit.structure.Structure;
import org.bukkit.util.BlockVector;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TheringssmppluginMod extends JavaPlugin implements Listener {
   public static JavaPlugin plugin;
   public static Server server;
   private static final String PACK_NAMESPACE = "theringssmp";
   private static final int PASSIVE_TICKS = 60;
   private static final Random RANDOM = new Random();
   private static final Map<TheringssmppluginMod.Ring, List<TheringssmppluginMod.Ability>> ABILITIES = new EnumMap<>(TheringssmppluginMod.Ring.class);
   private NamespacedKey ringKey;
   private NamespacedKey ringGrantedKey;
   private NamespacedKey modeKey;
   private NamespacedKey selectedKey;
   private NamespacedKey titanHealthKey;
   private NamespacedKey titanKnockbackKey;
   private NamespacedKey colossusKey;
   private final Map<UUID, Map<TheringssmppluginMod.Ability, Long>> cooldowns = new HashMap<>();
   private final Map<UUID, Long> disabledUntil = new HashMap<>();
   private final Map<UUID, Set<UUID>> trust = new HashMap<>();
   final Map<UUID, EnumSet<TheringssmppluginMod.Ring>> ownedCache = new HashMap<>();
   private final Map<UUID, Long> markedUntil = new HashMap<>();
   private final Map<UUID, Long> luckyUntil = new HashMap<>();
   private final Map<UUID, Long> goldRushUntil = new HashMap<>();
   private final Map<UUID, Deque<TheringssmppluginMod.Sample>> history = new HashMap<>();
   final Map<UUID, TheringssmppluginMod.Frozen> frozen = new HashMap<>();
   private BukkitTask frozenTask;
   private boolean inAbilityDamage = false;
   private final List<BlockDisplay> lockdownDisplays = new ArrayList<>();
   private final Map<UUID, Map<UUID, Long>> whirlpoolHeld = new HashMap<>();
   private final Map<UUID, List<BlockDisplay>> boulders = new HashMap<>();
   private final Map<UUID, Integer> photoTicks = new HashMap<>();
   private final Map<UUID, Long> growReadyAt = new HashMap<>();
   private final Map<UUID, Long> throwReadyAt = new HashMap<>();
   private NamespacedKey elyKey;
   private NamespacedKey tideSwordKey;
   private NamespacedKey fastFurnaceKey;
   private NamespacedKey cryoSpeedKey;
   private final Map<UUID, TheringssmppluginMod.Stasis> stasis = new HashMap<>();
   private final Map<Block, UUID> fastBrewers = new HashMap<>();
   private TheringssmppluginMod.TimeStopState timeStop;
   private final List<List<TheringssmppluginMod.DrainedBlock>> drainedPending = new ArrayList<>();
   private final Map<UUID, Integer> harmonyCombo = new HashMap<>();
   private final Map<UUID, Long> harmonyComboAt = new HashMap<>();
   private final Map<UUID, UUID> lifeBound = new HashMap<>();
   private final Map<UUID, Long> lifeRings = new HashMap<>();
   private final Map<UUID, Long> bubbleUntil = new HashMap<>();
   private final Map<UUID, Double> bubblePool = new HashMap<>();
   private final Set<UUID> doubleJumpGranted = new HashSet<>();
   private final Map<UUID, Long> doubleJumpReadyAt = new HashMap<>();
   private final Map<UUID, Long> windSafeUntil = new HashMap<>();
   private final Map<UUID, ItemStack> elySaved = new HashMap<>();
   private final Map<UUID, BukkitTask> elyTasks = new HashMap<>();
   private final Map<UUID, Long> elyReadyAt = new HashMap<>();
   private static final int ELY_TICKS = 160;
   private static final long DOUBLE_JUMP_COOLDOWN_MS = 10000L;
   private static final long ELY_COOLDOWN_MS = 10000L;
   private final List<TheringssmppluginMod.FnCommand> pluginCommands = new ArrayList<>();
   private static final Set<String> DISABLED_COMMANDS;
   private static volatile Predicate<CommandSender> adminCheck;
   private static final int LORE_WIDTH = 46;
   private boolean offhandOnly;
   private final Map<UUID, Integer> commandSignature;
   private final Set<UUID> noCooldown;
   private static final long NO_COOLDOWN_MS = 100L;
   private static final double[] DEFAULT_ENERGY_COOLDOWN_REDUCTION;
   private double[] energyCooldownReduction;
   private final Map<UUID, EnumMap<TheringssmppluginMod.Ring, Integer>> ringLevels;
   private final Map<TheringssmppluginMod.Ability, TheringssmppluginMod.AbilitySettings> abilitySettings;
   final Set<TheringssmppluginMod.Ring> disabledRings;
   private static final double DAMAGE_BASE_HEARTS = 3.0;
   private double globalDamage;
   private double globalCooldown;
   private double globalDuration;
   private double particleIntensity;
   boolean liteFx = true;
   private int particleCap = 32;
   TheringssmppluginMod.Ability currentAbility;
   private static final Map<TheringssmppluginMod.Ability, List<TheringssmppluginMod.MoveParam>> MOVE_PARAMS;
   private static final Map<TheringssmppluginMod.Ring, List<TheringssmppluginMod.MoveParam>> RING_PARAMS;
   private final Map<String, Double> moveValues;
   private static final long PROC_COOLDOWN_MS = 5000L;
   private final Map<String, Long> procReadyAt;
   private static final Map<String, String[]> PROC_PARAMS;
   private int moveGeneration;
   private final Set<Runnable> activeStops;
   private static final Set<Material> GRASSY;
   private static final double VINE_PULL_ENEMY_REACH = 15.0;
   private final Set<UUID> prisonLocked;
   private final Set<UUID> prisonGravity;
   private final Map<UUID, Long> prisonKnock;
   private static final EnumSet<EntityType> UNDEAD;
   private static final EnumSet<Material> CROP_BLOCKS;
   private static final PotionEffectType[] NEGATIVE_EFFECTS;
   private static final int HARMONY_MEND = 16;
   private static final double WILT_HEALTH_DEFAULT = 4.0;
   private static final long WILT_TICKS = 400L;
   private final Map<UUID, Long> wiltedUntil;
   private final Map<UUID, UUID> wiltMarks;
   private final Set<UUID> wiltLocked;
   private static final long RING_OF_LIFE_TICKS = 500L;
   private final Map<UUID, Integer> critChain;
   private final Map<UUID, Long> critChainAt;
   private final Map<UUID, Long> proteinUntil;
   private final Map<UUID, TheringssmppluginMod.BoneCrusher> boneCrushers;
   private final Map<UUID, Long> liftedUntil;
   private final Map<UUID, Integer> surgeCombo;
   private final Map<UUID, Long> surgeComboAt;
   private final Map<UUID, TheringssmppluginMod.FlashCharges> flashCharges;
   private final Set<UUID> stormRunning;
   private final Map<UUID, Inventory> pouches;
   private final List<Entity> slotEntities;
   private static final int[] REEL_LOCK;
   private static final int SLOT_TOTAL = 70;
   private final Map<TheringssmppluginMod.Ring, ItemStack> ringIcons;
   private final Map<BlockDisplay, float[]> slotSpecs;
   private static final String[] FORTUNE_BUFF_NAMES;
   private static final double HEX_PHASE_CHANCE = 0.1;
   private static final double HEX_POTION_CHANCE = 0.05;
   private static final int HAUNT_TICKS = 200;
   private static final double HAUNT_RANGE = 10.0;
   private static final int REALM_TICKS = 1200;
   private static final double REALM_RADIUS = 10.0;
   private final Map<UUID, TheringssmppluginMod.Haunt> haunting;
   private final Map<UUID, TheringssmppluginMod.Realm> realms;
   private static final PotionEffectType[] HEX_EFFECTS;
   private final Map<UUID, long[]> curseMarks;
   private final Map<UUID, UUID> curseOwners;
   private final Map<UUID, Long> locatorUntil;
   private static final int HEX_MOB_TICKS = 400;
   private NamespacedKey hexMobsKey;
   private NamespacedKey hexMobTag;
   private final Set<UUID> hexTurned;
   private final Set<UUID> hexRunning;
   private final Set<UUID> floatyRespawn;
   private final Set<UUID> lockdownHeld;
   private static final int BUBBLE_MAX_HITS = 7;
   private static final int BUBBLE_MAX_FULL_HITS = 5;
   private static final double BUBBLE_FULL_HIT_DAMAGE = 6.0;
   private final Map<UUID, Integer> bubbleHits;
   private final Map<UUID, Integer> bubbleFullHits;
   private final List<Entity> effectEntities;
   private final Map<Block, BlockData> waveWater;
   private static final int WAVE_MAX_HEIGHT = 8;
   private static final int WAVE_REACH = 4;
   private static final double WAVE_SURF_AHEAD = 1.0;
   private static final int WAVE_FALL_START = 36;
   private static final int WAVE_FALL_TICKS = 20;
   private static final double TSUNAMI_RANGE = 15.0;
   private static final double TSUNAMI_SURF_RANGE = 20.0;
   private final Map<UUID, TheringssmppluginMod.SurfRide> surfRides;
   private final Map<UUID, Input> surfInput;
   private NamespacedKey surfKey;
   private static final double SURF_BOARD_LEAD = 2.0;
   private static final float[][] SURFBOARD_WOOD;
   private static final float[][] SURFBOARD_WAVES;
   private static final float SURFBOARD_DECK_X = 0.19515625F;
   private static final float SURFBOARD_STAND_Y = 1.95F;
   private static final TheringssmppluginMod.MeteorType METEOR_EMBER;
   private static final TheringssmppluginMod.MeteorType METEOR_PEBBLE;
   private static final TheringssmppluginMod.MeteorType[] METEORS;
   private final Set<UUID> tornadoHeld;
   private final Set<UUID> tornadoFlight;
   private static final double TORNADO_RANGE = 15.0;
   private static final int ABSTRACTION_TICKS = 400;
   private static final String[] MONSTER_NAMES;
   private static final long[] MONSTER_COOLDOWN_MS;
   private final Map<UUID, TheringssmppluginMod.DoorSet> pendingExit;
   private final Map<UUID, Long> doorTeleportReadyAt;
   private final Map<UUID, TheringssmppluginMod.Abstraction> abstracted;
   private final Set<UUID> rottenWheels;
   private static final int GOLDEN_SLOWNESS = 1;
   private static final int GOLDEN_STRENGTH = 1;
   private static final int HAUNTING_TICKS = 100;
   private static final int HAUNTING_FREEZE_TICKS = 60;
   private static final float GHOST_FRONT_YAW = 0.0F;
   private static final int HAUNTING_MAX_TOUCHES = 2;
   private static final double ITS_ME_RANGE = 14.0;
   private static final int ITS_ME_TICKS = 120;
   private static final double TELEPORT_RANGE = 20.0;
   private static final int SPRING_BUFF_TICKS = 200;
   private static final double SPRING_SIGHT_RANGE = 40.0;
   private static final double AXE_THROW_DAMAGE = 14.0;
   private static final double AXE_THROW_NORMAL_DAMAGE = 9.0;
   private static final long AXE_THROW_COOLDOWN_MS = 5000L;
   private static final long AXE_THROW_NORMAL_COOLDOWN_MS = 10000L;
   private static final float AXE_SPIN_DIRECTION = 1.0F;
   private static final double JUMPSCARE_RANGE = 50.0;
   private static final int JUMPSCARE_VANISH_TICKS = 15;
   private static final int JUMPSCARE_BUFF_TICKS = 100;
   private static final int JUMPSCARE_STUN_TICKS = 40;
   private static final double FIRE_AXE_DAMAGE = 12.0;
   private final NamespacedKey fireAxeBuffedKey;
   private final NamespacedKey fireAxeKey;
   private final NamespacedKey fireAxeDamageKey;
   private final NamespacedKey fireAxeSpeedKey;
   private static final String SIGHT_TEAM = "rings_sight";
   private final Map<UUID, TheringssmppluginMod.SightGlow> sightGlows;
   private final Map<UUID, Long> axeThrowReadyAt;
   private static final double SB_KNIFE_DAMAGE = 8.0;
   private static final double SB_STUFF_BONUS = 4.0;
   private static final double SB_SPRINGLOCK_DAMAGE = 16.0;
   private static final long SB_SLASH_COOLDOWN_MS = 1500L;
   private static final int FOLLOW_ME_TICKS = 400;
   private static final boolean HEAD_FRONT_IS_NORTH = true;
   private static final int PSYCHIC_TICKS = 400;
   private static final double PSYCHIC_RANGE = 25.0;
   private final Map<UUID, UUID> psychicMarks;
   private static final EnumSet<Material> ICY_GROUND;
   private static final long FROST_WALKER_MS = 30000L;
   private static final long FROST_COOLDOWN_MS = 10000L;
   private static final int ICE_AGE_TICKS = 900;
   private final Map<UUID, Long> frostUntil;
   private final Map<UUID, Long> frostReadyAt;
   private final Set<UUID> iceWalkers;
   private final Set<UUID> iceWalkCancel;
   private final Set<UUID> prisonCancel;
   private final List<BlockDisplay> iceDisplays;
   private boolean cryoReapplying;
   private static final int CRYO_FREEZE_TICKS = 80;
   private final Map<String, Map<Block, TheringssmppluginMod.SnowEdit>> visualFrost;
   private final Map<Block, TheringssmppluginMod.SnowEdit> iceAgeSnow;
   private static final String[] FROST_BLOCK_NAMES;
   private static final Set<Material> FROST_BLOCKS;
   private final Map<Block, TheringssmppluginMod.FrostSpec> frostSpecs;
   private final Map<Block, ItemDisplay> frostDisplays;
   private NamespacedKey deathCountKey;
   private NamespacedKey keptRingsKey;
   private final Map<UUID, ItemStack[]> keptRings;
   private final Map<UUID, List<Component>> deathNotices;
   private static final Set<TheringssmppluginMod.Ring> EXTRA_RINGS;
   private static final Set<TheringssmppluginMod.Ring> LEVEL_MODEL_RINGS;
   private NamespacedKey energyKey;
   private int energyMaxStack;
   private boolean energyDropOnDeath;
   private int energyDropAmount;
   private NamespacedKey rerollerKey;
   private NamespacedKey levelKey;
   private static final TheringssmppluginMod.Ring[][] RING_LINES;
   private static final int MAX_LEVEL = 4;
   private static final Set<String> PROTECTED_COMMANDS;
   private final Map<String, TheringssmppluginMod.RecipeDef> recipes;
   private static final int[] RECIPE_GRID;
   final List<Entity> fxEntities;

   public TheringssmppluginMod() {
      adminCheck = this::isAdmin;
      this.offhandOnly = true;
      this.commandSignature = new HashMap<>();
      this.noCooldown = new HashSet<>();
      this.energyCooldownReduction = (double[])DEFAULT_ENERGY_COOLDOWN_REDUCTION.clone();
      this.ringLevels = new HashMap<>();
      this.abilitySettings = new EnumMap<>(TheringssmppluginMod.Ability.class);
      this.disabledRings = EnumSet.noneOf(TheringssmppluginMod.Ring.class);
      this.globalDamage = 1.0;
      this.globalCooldown = 1.0;
      this.globalDuration = 1.0;
      this.particleIntensity = 1.0;
      this.moveValues = new HashMap<>();
      this.procReadyAt = new HashMap<>();
      this.moveGeneration = 0;
      this.activeStops = new HashSet<>();
      this.prisonLocked = new HashSet<>();
      this.prisonGravity = new HashSet<>();
      this.prisonKnock = new HashMap<>();
      this.wiltedUntil = new HashMap<>();
      this.wiltMarks = new HashMap<>();
      this.wiltLocked = new HashSet<>();
      this.critChain = new HashMap<>();
      this.critChainAt = new HashMap<>();
      this.proteinUntil = new HashMap<>();
      this.boneCrushers = new HashMap<>();
      this.liftedUntil = new HashMap<>();
      this.surgeCombo = new HashMap<>();
      this.surgeComboAt = new HashMap<>();
      this.flashCharges = new HashMap<>();
      this.stormRunning = new HashSet<>();
      this.pouches = new HashMap<>();
      this.slotEntities = new ArrayList<>();
      this.ringIcons = new EnumMap<>(TheringssmppluginMod.Ring.class);
      this.slotSpecs = new IdentityHashMap<>();
      this.haunting = new HashMap<>();
      this.realms = new HashMap<>();
      this.curseMarks = new HashMap<>();
      this.curseOwners = new HashMap<>();
      this.locatorUntil = new HashMap<>();
      this.hexTurned = new HashSet<>();
      this.hexRunning = new HashSet<>();
      this.floatyRespawn = new HashSet<>();
      this.lockdownHeld = new HashSet<>();
      this.bubbleHits = new HashMap<>();
      this.bubbleFullHits = new HashMap<>();
      this.effectEntities = new ArrayList<>();
      this.waveWater = new HashMap<>();
      this.surfRides = new HashMap<>();
      this.surfInput = new HashMap<>();
      this.tornadoHeld = new HashSet<>();
      this.tornadoFlight = new HashSet<>();
      this.pendingExit = new HashMap<>();
      this.doorTeleportReadyAt = new HashMap<>();
      this.abstracted = new HashMap<>();
      this.rottenWheels = new HashSet<>();
      this.fireAxeBuffedKey = new NamespacedKey("theringssmp", "fire_axe_buffed");
      this.fireAxeKey = new NamespacedKey("theringssmp", "fire_axe");
      this.fireAxeDamageKey = new NamespacedKey("theringssmp", "fire_axe_damage");
      this.fireAxeSpeedKey = new NamespacedKey("theringssmp", "fire_axe_speed");
      this.sightGlows = new HashMap<>();
      this.axeThrowReadyAt = new HashMap<>();
      this.psychicMarks = new HashMap<>();
      this.frostUntil = new HashMap<>();
      this.frostReadyAt = new HashMap<>();
      this.iceWalkers = new HashSet<>();
      this.iceWalkCancel = new HashSet<>();
      this.prisonCancel = new HashSet<>();
      this.iceDisplays = new ArrayList<>();
      this.cryoReapplying = false;
      this.visualFrost = new HashMap<>();
      this.iceAgeSnow = new HashMap<>();
      this.frostSpecs = new HashMap<>();
      this.frostDisplays = new HashMap<>();
      this.keptRings = new HashMap<>();
      this.deathNotices = new HashMap<>();
      this.energyMaxStack = 16;
      this.energyDropOnDeath = true;
      this.energyDropAmount = 1;
      this.recipes = new LinkedHashMap<>();
      TheringssmppluginMod.RecipeDef energy = new TheringssmppluginMod.RecipeDef("energy", "Energy", Material.ECHO_SHARD);
      energy.grid = new String[]{"", "AMETHYST_SHARD", "", "AMETHYST_SHARD", "ECHO_SHARD", "AMETHYST_SHARD", "", "AMETHYST_SHARD", ""};
      this.recipes.put(energy.id, energy);
      TheringssmppluginMod.RecipeDef reroller = new TheringssmppluginMod.RecipeDef("ring_reroller", "Ring Reroller", Material.NETHER_STAR);
      reroller.grid = new String[]{"ENERGY", "ENERGY", "ENERGY", "ENERGY", "NETHER_STAR", "ENERGY", "ENERGY", "ENERGY", "ENERGY"};
      this.recipes.put(reroller.id, reroller);
      this.fxEntities = new ArrayList<>();
   }

   public void onEnable() {
      NewRings.install(this);
      PsychicRing.install(this);
      FortuneBoost.install(this);
      plugin = this;
      server = this.getServer();
      this.ringKey = new NamespacedKey(this, "ring_type");
      this.levelKey = new NamespacedKey(this, "ring_level");
      this.modeKey = new NamespacedKey(this, "control_mode");
      this.energyKey = new NamespacedKey(this, "energy_item");
      this.ringGrantedKey = new NamespacedKey(this, "join_ring_granted");
      this.rerollerKey = new NamespacedKey(this, "ring_reroller");
      this.loadRingSettings();
      this.selectedKey = new NamespacedKey(this, "selected_ring");
      this.titanHealthKey = new NamespacedKey(this, "titan_health");
      this.titanKnockbackKey = new NamespacedKey(this, "titan_knockback");
      this.colossusKey = new NamespacedKey(this, "colossus_health");
      this.elyKey = new NamespacedKey(this, "cyclone_ely");
      this.tideSwordKey = new NamespacedKey(this, "tide_trident_speed");
      this.fastFurnaceKey = new NamespacedKey(this, "volcanic_furnace");
      this.cryoSpeedKey = new NamespacedKey(this, "cryo_speed");
      this.surfKey = new NamespacedKey(this, "tsunami_surf");
      this.deathCountKey = new NamespacedKey(this, "deaths_since_level_loss");
      this.keptRingsKey = new NamespacedKey(this, "kept_rings");
      Bukkit.getScheduler().runTaskTimer(this, this::tickFastBrewers, 2L, 2L);
      this.getServer().getPluginManager().registerEvents(this, this);
      String ns = "theringssmp";
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "ability",
               "Use one of your ring abilities",
               "/ability <1|2> [ring] | /ability ring <ring> | /ability mode <commands|click>",
               List.of("abil"),
               this::cmdAbility,
               this::completeAbility
            )
            .needs("Any ring")
            .visibleWhen(this::canUseAbilityCommands)
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "abilitymode",
               "Switch between /ability commands and right-click controls",
               "/abilitymode [commands|click]",
               List.of("abilmode"),
               this::cmdMode,
               (s, a) -> a.length == 1 ? this.filter(List.of("commands", "click"), a[0]) : List.of()
            )
            .needs("Any ring")
            .visibleWhen(this::canUseAbilityCommands)
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "ring", "Give yourself or a player a ring", "/ring <type|all> [player] [amount]", List.of("rings"), this::cmdGive, this::completeGive
            )
            .needs("Ops")
            .visibleWhen(this::canGive)
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "extrarings",
               "List (and give) extra rings that don't appear normally",
               "/extrarings [ring] [player] [amount]",
               List.of("extras"),
               this::cmdExtraRings,
               this::completeExtraRings
            )
            .needs("Ops")
            .visibleWhen(this::canGive)
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "energy",
               "Give energy items that level up a ring (ops)",
               "/energy [player] [amount]",
               List.of(),
               this::cmdEnergy,
               (s, a) -> !this.canGive(s) ? List.of() : (a.length == 1 ? this.completePlayers(s, a) : (a.length == 2 ? List.of("1", "16") : List.of()))
            )
            .needs("Ops")
            .visibleWhen(this::canGive)
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "ringsmodmenu",
               "Open the moderator menu (ops)",
               "/ringsmodmenu [player]",
               List.of("ringmenu", "rmm"),
               this::cmdModMenu,
               (s, a) -> a.length == 1 ? this.completePlayers(s, a) : List.of()
            )
            .needs("Ops")
            .visibleWhen(this::canMod)
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "spiritmobs", "See and drop the mobs stored in your Hex Ring", "/spiritmobs", List.of("hexmobs"), this::cmdSpiritMobs, (s, a) -> List.of()
            )
            .needs("Hex Ring")
            .visibleWhen(sender -> sender instanceof Player p && this.ownsRing(p, TheringssmppluginMod.Ring.HEX))
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand("ely", "Summon temporary elytra (Cyclone Ring)", "/ely", List.of(), this::cmdEly, (s, a) -> List.of())
            .needs("Cyclone Ring")
            .visibleWhen(sender -> sender instanceof Player p && this.ownsRing(p, TheringssmppluginMod.Ring.CYCLONE))
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "frost", "Frost Walker for 30 seconds (Cryo Ring)", "/frost", List.of("frostwalker"), this::cmdFrost, (s, a) -> List.of()
            )
            .needs("Cryo Ring")
            .visibleWhen(sender -> sender instanceof Player p && this.ownsRing(p, TheringssmppluginMod.Ring.CRYO))
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "tsunamisurftoggle", "Surf your Tsunami on a surfboard (Tide Ring)", "/tsunamisurftoggle", List.of(), this::cmdSurfToggle, (s, a) -> List.of()
            )
            .needs("Everyone (you need a Tide Ring to surf)")
      );
      this.reg(
         "levitation",
         new TheringssmppluginMod.FnCommand(
               "levitation",
               "Toggle your Psychic Ring levitation",
               "/levitation [on|off|status]",
               List.of("levitate"),
               LevitationToggle::command,
               (s, a) -> List.of()
            )
            .needs("Everyone (you need a Psychic Ring)")
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
            "trust", "Trust a player so your ring abilities help them", "/trust <player>", List.of(), this::cmdTrust, this::completePlayers
         )
      );
      this.reg(
         ns, new TheringssmppluginMod.FnCommand("untrust", "Stop trusting a player", "/untrust <player>", List.of(), this::cmdUntrust, this::completePlayers)
      );
      this.reg(
         ns, new TheringssmppluginMod.FnCommand("trustlist", "List the players you trust", "/trustlist", List.of(), this::cmdTrustList, (s, a) -> List.of())
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "keeprings",
               "Rings stay in the inventory when their owner dies (on by default)",
               "/keeprings [on|off]",
               List.of(),
               this::cmdKeepRings,
               (s, a) -> a.length == 1 ? this.filter(List.of("on", "off"), a[0]) : List.of()
            )
            .needs("Ops")
            .visibleWhen(this::isStaff)
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "ringlevelloss",
               "Rings drop a level when their owner dies: turn it on/off and set how many deaths it takes",
               "/ringlevelloss [on|off|status|deaths <number>]",
               List.of("levelloss"),
               this::cmdRingLevelLoss,
               (s, a) -> a.length == 1
                  ? this.filter(List.of("on", "off", "status", "deaths"), a[0])
                  : (a.length == 2 && a[0].equalsIgnoreCase("deaths") ? this.filter(List.of("1", "2", "3", "5", "10"), a[1]) : List.of())
            )
            .needs("Ops")
            .visibleWhen(this::isStaff)
      );
      this.reg(
         ns,
         new TheringssmppluginMod.FnCommand(
               "ringcommands",
               "List every command of this plugin, including the ring-only ones (ops)",
               "/ringcommands",
               List.of("rcmds", "ringhelp"),
               this::cmdRingCommands,
               (s, a) -> List.of()
            )
            .needs("Ops")
            .visibleWhen(this::isStaff)
      );
      this.loadTrust();
      Bukkit.getScheduler().runTaskTimer(this, () -> {
         for (Player player : Bukkit.getOnlinePlayers()) {
            this.tick(player);
         }
      }, 10L, 10L);
      this.getLogger()
         .info(
            "Theringssmpplugin loaded! ("
               + TheringssmppluginMod.Ring.values().length
               + " rings, "
               + TheringssmppluginMod.Ability.values().length
               + " abilities)"
         );
   }

   private void reg(String namespace, TheringssmppluginMod.FnCommand command) {
      this.pluginCommands.add(command);
      this.getServer().getCommandMap().register(namespace, command);
   }

   public void onDisable() {
      for (TheringssmppluginMod.RecipeDef def : this.recipes.values()) {
         Bukkit.removeRecipe(new NamespacedKey(this, "recipe_" + def.id));
      }

      this.cleanupMoves("The server is restarting");
      LiteFx.clearAll();

      for (Player online : Bukkit.getOnlinePlayers()) {
         NewRings.unwearAll(online);
      }

      if (!this.pouches.isEmpty()) {
         this.savePouches();
      }

      for (Player player : Bukkit.getOnlinePlayers()) {
         this.endEly(player);
         this.revokeDoubleJump(player);
         this.setModifier(player, Attribute.ATTACK_SPEED, this.tideSwordKey, 0.0, false);
         this.setModifier(player, Attribute.MAX_HEALTH, this.titanHealthKey, 0.0, false);
         this.setModifier(player, Attribute.KNOCKBACK_RESISTANCE, this.titanKnockbackKey, 0.0, false);
         this.setModifier(player, Attribute.MAX_HEALTH, this.colossusKey, 0.0, false);
         this.setScalarModifier(player, Attribute.MOVEMENT_SPEED, this.cryoSpeedKey, 0.0, false);
      }
   }

   private void cleanupMoves(String reason) {
      this.moveGeneration++;

      for (Runnable stop : new ArrayList<>(this.activeStops)) {
         stop.run();
      }

      this.activeStops.clear();
      this.fxCleanup();

      for (UUID id : new ArrayList<>(this.frozen.keySet())) {
         this.releaseFrozen(id);
      }

      for (BlockDisplay door : new ArrayList<>(this.lockdownDisplays)) {
         door.remove();
      }

      this.lockdownDisplays.clear();

      for (BlockDisplay ice : new ArrayList<>(this.iceDisplays)) {
         ice.remove();
      }

      this.iceDisplays.clear();

      for (Entry<Block, TheringssmppluginMod.SnowEdit> e : new ArrayList<>(this.iceAgeSnow.entrySet())) {
         this.revertSnowEdit(e.getKey(), e.getValue());
      }

      this.iceAgeSnow.clear();
      this.visualFrost.clear();
      this.frostSpecs.clear();

      for (ItemDisplay leftover : new ArrayList<>(this.frostDisplays.values())) {
         leftover.remove();
      }

      this.frostDisplays.clear();

      for (UUID id : new ArrayList<>(this.boulders.keySet())) {
         this.clearBoulders(id);
      }

      for (UUID id : new ArrayList<>(this.abstracted.keySet())) {
         Player abstractedPlayer = Bukkit.getPlayer(id);
         if (abstractedPlayer != null) {
            this.cleanupPomni(abstractedPlayer);
         }
      }

      for (TheringssmppluginMod.DoorSet door : new ArrayList<>(this.pendingExit.values())) {
         this.removeDoor(door);
      }

      this.pendingExit.clear();

      for (UUID idx : new ArrayList<>(this.tornadoHeld)) {
         this.releaseTornadoHold(idx);
      }

      for (Block block : new ArrayList<>(this.waveWater.keySet())) {
         this.restoreWaveWater(block);
      }

      for (Entity effect : new ArrayList<>(this.effectEntities)) {
         effect.remove();
      }

      this.effectEntities.clear();
      this.surfRides.clear();
      this.endTimeStop();

      for (UUID idx : new ArrayList<>(this.haunting.keySet())) {
         Player ghost = Bukkit.getPlayer(idx);
         if (ghost != null) {
            this.endHaunt(ghost, false);
         }
      }

      for (UUID casterId : new ArrayList<>(this.realms.keySet())) {
         this.endRealm(casterId);
      }

      for (Entity slot : new ArrayList<>(this.slotEntities)) {
         slot.remove();
      }

      this.slotEntities.clear();

      for (Player online : Bukkit.getOnlinePlayers()) {
         this.removeProtein(online);
      }

      this.stasis.clear();
      this.fastBrewers.clear();

      for (List<TheringssmppluginMod.DrainedBlock> drained : new ArrayList<>(this.drainedPending)) {
         this.restoreDrained(drained);
      }

      this.drainedPending.clear();
   }

   private Component plain(String text, TextColor color) {
      return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
   }

   private Component twoTone(String text, boolean bold) {
      Component out = Component.empty().decoration(TextDecoration.ITALIC, false);

      for (int i = 0; i < text.length(); i++) {
         Component letter = Component.text(String.valueOf(text.charAt(i)), i % 2 == 0 ? NamedTextColor.RED : NamedTextColor.BLUE);
         out = out.append(bold ? letter.decorate(TextDecoration.BOLD) : letter);
      }

      return out;
   }

   private Component ringHeader(TheringssmppluginMod.Ring ring, String text) {
      return ring == TheringssmppluginMod.Ring.POMNI ? this.twoTone(text.toUpperCase(), true) : this.header(text, ring.color);
   }

   private Component header(String text, NamedTextColor color) {
      return Component.text(text.toUpperCase(), color, new TextDecoration[]{TextDecoration.BOLD}).decoration(TextDecoration.ITALIC, false);
   }

   private List<String> wrap(String text, int width) {
      List<String> lines = new ArrayList<>();
      StringBuilder current = new StringBuilder();

      for (String word : text.split(" ")) {
         if (current.length() > 0 && current.length() + 1 + word.length() > width) {
            lines.add(current.toString());
            current.setLength(0);
         }

         if (current.length() > 0) {
            current.append(' ');
         }

         current.append(word);
      }

      if (current.length() > 0) {
         lines.add(current.toString());
      }

      return lines;
   }

   private void addWrapped(List<Component> lore, String text, String firstPrefix, String nextPrefix, TextColor color) {
      List<String> lines = this.wrap(text, 46 - firstPrefix.length());

      for (int i = 0; i < lines.size(); i++) {
         lore.add(this.plain((i == 0 ? firstPrefix : nextPrefix) + lines.get(i), color));
      }
   }

   private static String firstSentence(String text) {
      return text.split("(?<=[.!?])\\s+(?=[A-Z])")[0].trim();
   }

   private List<Component> buildLore(TheringssmppluginMod.Ring ring) {
      List<Component> lore = new ArrayList<>();
      TextColor body = (TextColor)(ring == TheringssmppluginMod.Ring.POMNI
         ? NamedTextColor.RED
         : TextColor.lerp(0.55F, TextColor.color(ring.dust.asRGB()), NamedTextColor.WHITE));
      lore.add(this.ringHeader(ring, "Passives"));
      if (ring.passives.isEmpty()) {
         lore.add(this.plain(" (blank)", body));
      }

      for (String passive : ring.passives) {
         this.addWrapped(lore, passive, "• ", "  ", body);
      }

      lore.add(this.ringHeader(ring, "Abilities"));
      List<TheringssmppluginMod.Ability> abilities = ABILITIES.get(ring);
      if (abilities.isEmpty()) {
         lore.add(this.plain(" (blank)", body));
      }

      for (TheringssmppluginMod.Ability a : abilities) {
         lore.add(
            ((TextComponent)Component.text(this.slotOf(a) + ". " + a.displayName, ring.color, new TextDecoration[]{TextDecoration.BOLD})
                  .append(
                     Component.text("  (" + (this.cooldownOf(a) == 0L ? "no cooldown" : this.cooldownOf(a) / 1000L + "s cooldown") + ")", NamedTextColor.GRAY)
                        .decoration(TextDecoration.BOLD, false)
                  ))
               .decoration(TextDecoration.ITALIC, false)
         );
      }

      lore.add(this.plain("/ability <number> to cast", ring.color));
      return lore;
   }

   private NamespacedKey ringModelKey(TheringssmppluginMod.Ring ring, int level) {
      return !LEVEL_MODEL_RINGS.contains(ring)
         ? new NamespacedKey("theringssmp", ring.id + "_ring")
         : new NamespacedKey("theringssmp", ring.id + "_ring_lvl" + Math.max(0, Math.min(4, level)));
   }

   private ItemStack createRing(TheringssmppluginMod.Ring ring) {
      return this.createRing(ring, 0);
   }

   private ItemStack createRing(TheringssmppluginMod.Ring ring, int level) {
      level = Math.max(0, Math.min(4, level));
      ItemStack item = new ItemStack(Material.AMETHYST_SHARD, 1);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(
         ring == TheringssmppluginMod.Ring.POMNI
            ? this.twoTone(ring.displayName, true)
            : Component.text(ring.displayName, ring.color, new TextDecoration[]{TextDecoration.BOLD}).decoration(TextDecoration.ITALIC, false)
      );
      List<Component> lore = this.buildLore(ring);
      if (lineOf(ring) != null || !EXTRA_RINGS.contains(ring)) {
         int shownLevel = lineOf(ring) != null ? this.levelOf(ring, null) : level;
         lore.add(0, this.plain("Level " + (shownLevel + 1) + "/5", ring.color));
         if (this.levelReduction(shownLevel) > 0.0) {
            lore.add(1, this.plain("Cooldowns -" + num(this.levelReduction(shownLevel)) + "%", NamedTextColor.AQUA));
         }
      }

      meta.lore(lore);
      meta.setEnchantmentGlintOverride(false);
      meta.setMaxStackSize(1);
      meta.setItemModel(this.ringModelKey(ring, level));
      meta.getPersistentDataContainer().set(this.ringKey, PersistentDataType.STRING, ring.id);
      meta.getPersistentDataContainer().set(this.levelKey, PersistentDataType.INTEGER, level);
      item.setItemMeta(meta);
      return item;
   }

   private TheringssmppluginMod.Ring ringOf(ItemStack item) {
      if (item != null && item.getType() == Material.AMETHYST_SHARD && item.hasItemMeta()) {
         String id = (String)item.getItemMeta().getPersistentDataContainer().get(this.ringKey, PersistentDataType.STRING);
         return id == null ? null : TheringssmppluginMod.Ring.fromId(id);
      } else {
         return null;
      }
   }

   private List<ItemStack> ringItems(Player player) {
      return this.offhandOnly ? Collections.singletonList(player.getInventory().getItemInOffHand()) : Arrays.asList(player.getInventory().getContents());
   }

   private EnumSet<TheringssmppluginMod.Ring> ringsOf(Player player) {
      EnumSet<TheringssmppluginMod.Ring> owned = EnumSet.noneOf(TheringssmppluginMod.Ring.class);

      for (ItemStack item : this.ringItems(player)) {
         TheringssmppluginMod.Ring ring = this.ringOf(item);
         if (ring != null) {
            owned.add(ring);
         }
      }

      return owned;
   }

   private EnumSet<TheringssmppluginMod.Ring> refreshRings(Player player) {
      EnumSet<TheringssmppluginMod.Ring> owned = this.ringsOf(player);
      this.ownedCache.put(player.getUniqueId(), owned);
      EnumMap<TheringssmppluginMod.Ring, Integer> levels = new EnumMap<>(TheringssmppluginMod.Ring.class);

      for (ItemStack item : this.ringItems(player)) {
         TheringssmppluginMod.Ring r = this.ringOf(item);
         if (r != null) {
            levels.merge(r, this.levelOf(r, item), Math::max);
         }
      }

      this.ringLevels.put(player.getUniqueId(), levels);
      this.updateCommandList(player);
      return owned;
   }

   private void updateCommandList(Player player) {
      int signature = (this.canUseAbilityCommands(player) ? 1 : 0)
         | (this.ownsRing(player, TheringssmppluginMod.Ring.CYCLONE) ? 2 : 0)
         | (this.ownsRing(player, TheringssmppluginMod.Ring.CRYO) ? 4 : 0)
         | (this.ownsRing(player, TheringssmppluginMod.Ring.TIDE) ? 8 : 0);
      Integer before = this.commandSignature.put(player.getUniqueId(), signature);
      if (signature != (before == null ? 0 : before)) {
         player.updateCommands();
      }
   }

   private boolean ownsRing(Player player, TheringssmppluginMod.Ring ring) {
      EnumSet<TheringssmppluginMod.Ring> owned = this.ownedCache.get(player.getUniqueId());
      return owned != null && owned.contains(ring);
   }

   private boolean canUseAbilityCommands(CommandSender sender) {
      if (!(sender instanceof Player player)) {
         return false;
      } else {
         EnumSet<TheringssmppluginMod.Ring> owned = this.ownedCache.get(player.getUniqueId());
         return owned != null && !owned.isEmpty() || this.isAbstracted(player);
      }
   }

   private EnumSet<TheringssmppluginMod.Ring> activeRings(Player player) {
      if (this.isDisabled(player)) {
         return EnumSet.noneOf(TheringssmppluginMod.Ring.class);
      } else {
         EnumSet<TheringssmppluginMod.Ring> cached = this.ownedCache.get(player.getUniqueId());
         if (cached == null) {
            return EnumSet.noneOf(TheringssmppluginMod.Ring.class);
         } else if (this.disabledRings.isEmpty()) {
            return cached;
         } else {
            EnumSet<TheringssmppluginMod.Ring> copy = EnumSet.copyOf(cached);
            copy.removeAll(this.disabledRings);
            return copy;
         }
      }
   }

   private boolean isDisabled(Player player) {
      Long until = this.disabledUntil.get(player.getUniqueId());
      return until != null && until > System.currentTimeMillis();
   }

   private void giveRing(Player target, TheringssmppluginMod.Ring ring, int amount) {
      for (int i = 0; i < amount; i++) {
         ItemStack stack = this.createRing(ring);
         if (this.offhandOnly && target.getInventory().getItemInOffHand().getType().isAir()) {
            target.getInventory().setItemInOffHand(stack);
         } else {
            Map<Integer, ItemStack> leftover = target.getInventory().addItem(new ItemStack[]{stack});

            for (ItemStack extra : leftover.values()) {
               target.getWorld().dropItemNaturally(target.getLocation(), extra);
            }
         }
      }

      this.refreshRings(target);
   }

   private TheringssmppluginMod.Mode modeOf(Player player) {
      String value = (String)player.getPersistentDataContainer().get(this.modeKey, PersistentDataType.STRING);
      return "CLICK".equals(value) ? TheringssmppluginMod.Mode.CLICK : TheringssmppluginMod.Mode.COMMANDS;
   }

   private void setMode(Player player, TheringssmppluginMod.Mode mode) {
      player.getPersistentDataContainer().set(this.modeKey, PersistentDataType.STRING, mode.name());
   }

   private boolean cmdMode(CommandSender sender, String[] args) {
      if (!(sender instanceof Player self)) {
         sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
         return true;
      } else {
         TheringssmppluginMod.Mode wanted;
         if (args.length == 0) {
            wanted = this.modeOf(self) == TheringssmppluginMod.Mode.COMMANDS ? TheringssmppluginMod.Mode.CLICK : TheringssmppluginMod.Mode.COMMANDS;
         } else if (!args[0].equalsIgnoreCase("click") && !args[0].equalsIgnoreCase("clicks") && !args[0].equalsIgnoreCase("rightclick")) {
            if (!args[0].equalsIgnoreCase("commands") && !args[0].equalsIgnoreCase("command") && !args[0].equalsIgnoreCase("cmd")) {
               self.sendMessage(Component.text("Usage: /abilitymode [commands|click]", NamedTextColor.YELLOW));
               return true;
            }

            wanted = TheringssmppluginMod.Mode.COMMANDS;
         } else {
            wanted = TheringssmppluginMod.Mode.CLICK;
         }

         this.setMode(self, wanted);
         if (wanted == TheringssmppluginMod.Mode.CLICK) {
            self.sendMessage(
               Component.text(
                  "Click mode ON: hold a ring (either hand), Sneak + Right-click = switch ability, Right-click = use it. (/ability still works too)",
                  NamedTextColor.GREEN
               )
            );
         } else {
            self.sendMessage(Component.text("Command mode ON: use /ability 1 and /ability 2.", NamedTextColor.GREEN));
         }

         return true;
      }
   }

   private boolean isTrusted(Player owner, Player other) {
      Set<UUID> set = this.trust.get(owner.getUniqueId());
      return set != null && set.contains(other.getUniqueId());
   }

   boolean isFriend(Player owner, Entity entity) {
      return entity.equals(owner) ? true : entity instanceof Player other && this.isTrusted(owner, other);
   }

   private boolean isEnemy$orig(Player owner, Entity entity) {
      if (!(entity instanceof LivingEntity living && !entity.equals(owner) && !(entity instanceof ArmorStand) && !living.isDead())) {
         return false;
      } else if (entity instanceof Player other) {
         GameMode mode = other.getGameMode();
         return mode != GameMode.SPECTATOR && mode != GameMode.CREATIVE ? !this.isTrusted(owner, other) : false;
      } else {
         return !(entity instanceof Tameable pet && pet.getOwner() != null && pet.getOwner().getUniqueId().equals(owner.getUniqueId()));
      }
   }

   List<LivingEntity> enemiesNear(Player owner, Location center, double radius) {
      List<LivingEntity> out = new ArrayList<>();

      for (LivingEntity living : center.getWorld().getNearbyLivingEntities(center, radius)) {
         if (this.isEnemy(owner, living)) {
            out.add(living);
         }
      }

      return out;
   }

   private List<Player> friendsNear(Player owner, Location center, double radius) {
      List<Player> out = new ArrayList<>();

      for (LivingEntity living : center.getWorld().getNearbyLivingEntities(center, radius)) {
         if (living instanceof Player p && p.getGameMode() != GameMode.SPECTATOR && this.isFriend(owner, p)) {
            out.add(p);
         }
      }

      return out;
   }

   private void loadTrust() {
      try {
         ConfigurationSection section = this.getConfig().getConfigurationSection("trust");
         if (section == null) {
            return;
         }

         for (String key : section.getKeys(false)) {
            try {
               Set<UUID> set = new HashSet<>();

               for (String s : this.getConfig().getStringList("trust." + key)) {
                  set.add(UUID.fromString(s));
               }

               this.trust.put(UUID.fromString(key), set);
            } catch (IllegalArgumentException var7) {
            }
         }
      } catch (Exception var8) {
         this.getLogger().warning("Could not load trust data: " + var8.getMessage());
      }
   }

   private void saveTrust() {
      try {
         this.getConfig().set("trust", null);

         for (Entry<UUID, Set<UUID>> entry : this.trust.entrySet()) {
            List<String> list = new ArrayList<>();

            for (UUID id : entry.getValue()) {
               list.add(id.toString());
            }

            this.getConfig().set("trust." + entry.getKey(), list);
         }

         this.saveConfig();
      } catch (Exception var6) {
         this.getLogger().warning("Could not save trust data: " + var6.getMessage());
      }
   }

   private boolean cmdTrust(CommandSender sender, String[] args) {
      if (sender instanceof Player self) {
         if (args.length < 1) {
            self.sendMessage(Component.text("Usage: /trust <player>", NamedTextColor.YELLOW));
            return true;
         } else {
            Player target = Bukkit.getPlayerExact(args[0]);
            if (target != null && !target.equals(self)) {
               this.trust.computeIfAbsent(self.getUniqueId(), k -> new HashSet<>()).add(target.getUniqueId());
               this.saveTrust();
               self.sendMessage(
                  Component.text("You now trust " + target.getName() + ". Your ring abilities will not hurt them and will help them.", NamedTextColor.GREEN)
               );
               return true;
            } else {
               self.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
               return true;
            }
         }
      } else {
         sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
         return true;
      }
   }

   private boolean cmdUntrust(CommandSender sender, String[] args) {
      if (sender instanceof Player self) {
         if (args.length < 1) {
            self.sendMessage(Component.text("Usage: /untrust <player>", NamedTextColor.YELLOW));
            return true;
         } else {
            Set<UUID> set = this.trust.get(self.getUniqueId());
            Player online = Bukkit.getPlayerExact(args[0]);
            UUID id = online != null ? online.getUniqueId() : Bukkit.getOfflinePlayer(args[0]).getUniqueId();
            if (set != null && set.remove(id)) {
               this.saveTrust();
               self.sendMessage(Component.text("You no longer trust " + args[0] + ".", NamedTextColor.YELLOW));
               return true;
            } else {
               self.sendMessage(Component.text("You don't trust that player.", NamedTextColor.RED));
               return true;
            }
         }
      } else {
         sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
         return true;
      }
   }

   private boolean cmdTrustList(CommandSender sender, String[] args) {
      if (sender instanceof Player self) {
         Set<UUID> set = this.trust.getOrDefault(self.getUniqueId(), Collections.emptySet());
         if (set.isEmpty()) {
            self.sendMessage(Component.text("You don't trust anyone.", NamedTextColor.GRAY));
            return true;
         } else {
            List<String> names = new ArrayList<>();

            for (UUID id : set) {
               String name = Bukkit.getOfflinePlayer(id).getName();
               names.add(name != null ? name : id.toString());
            }

            self.sendMessage(Component.text("Trusted: " + String.join(", ", names), NamedTextColor.GREEN));
            return true;
         }
      } else {
         sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
         return true;
      }
   }

   private void tick(Player player) {
      EnumSet<TheringssmppluginMod.Ring> owned = this.refreshRings(player);
      EnumSet<TheringssmppluginMod.Ring> active = this.isDisabled(player) ? EnumSet.noneOf(TheringssmppluginMod.Ring.class) : owned;
      if (!this.windSafeUntil.isEmpty()) {
         long nowMs = System.currentTimeMillis();
         this.windSafeUntil.values().removeIf(t -> t < nowMs);
      }

      if (!active.contains(TheringssmppluginMod.Ring.CYCLONE)) {
         this.revokeDoubleJump(player);
      }

      this.setModifier(
         player,
         Attribute.ATTACK_SPEED,
         this.tideSwordKey,
         this.ringParam(TheringssmppluginMod.Ring.TIDE, "swordSpeed", 0.5),
         active.contains(TheringssmppluginMod.Ring.TIDE) && player.getInventory().getItemInMainHand().getType() == Material.TRIDENT
      );
      this.cryoSpeed(player, active.contains(TheringssmppluginMod.Ring.CRYO));
      if (!active.isEmpty() && player.getGameMode() != GameMode.SPECTATOR) {
         for (TheringssmppluginMod.Ring ring : active) {
            if (ring == TheringssmppluginMod.Ring.CYCLONE) {
               this.cycloneDoubleJump(player);
            } else if (ring == TheringssmppluginMod.Ring.TIDE) {
               this.passive(player, PotionEffectType.WATER_BREATHING, 0);
               if (player.isInWater()) {
                  this.passive(player, PotionEffectType.DOLPHINS_GRACE, this.ringParamInt(TheringssmppluginMod.Ring.TIDE, "dolphinLevel", 1) - 1);
               }
            } else if (ring == TheringssmppluginMod.Ring.VOLCANIC) {
               this.passive(player, PotionEffectType.FIRE_RESISTANCE, 0);
            } else if (ring == TheringssmppluginMod.Ring.TIME) {
               player.removePotionEffect(PotionEffectType.MINING_FATIGUE);
               player.removePotionEffect(PotionEffectType.SLOWNESS);
            } else if (ring == TheringssmppluginMod.Ring.HARMONY) {
               this.passive(player, PotionEffectType.REGENERATION, this.ringParamInt(TheringssmppluginMod.Ring.HARMONY, "regenLevel", 1) - 1);
               this.passive(player, PotionEffectType.SPEED, this.ringParamInt(TheringssmppluginMod.Ring.HARMONY, "speedLevel", 1) - 1);
               player.removePotionEffect(PotionEffectType.POISON);
               player.removePotionEffect(PotionEffectType.WITHER);
            } else if (ring == TheringssmppluginMod.Ring.CRYO) {
               if (!this.frozen.containsKey(player.getUniqueId())) {
                  player.setFreezeTicks(0);
               }
            } else if (ring == TheringssmppluginMod.Ring.VERDANT) {
               this.photosynthesis(player);
            } else if (ring == TheringssmppluginMod.Ring.HEX) {
               this.hexCalmUndead(player);
            } else if (ring == TheringssmppluginMod.Ring.TITAN) {
               this.titanTick(player);
            } else if (ring == TheringssmppluginMod.Ring.SURGE) {
               this.surgeTick(player);
            } else if (ring == TheringssmppluginMod.Ring.FORTUNE) {
               this.fortuneTick(player);
            }
         }
      }
   }

   private void passive(Player player, PotionEffectType type, int amplifier) {
      PotionEffect current = player.getPotionEffect(type);
      if (current == null || current.getAmplifier() <= amplifier && current.getDuration() <= 100) {
         player.addPotionEffect(new PotionEffect(type, 60, amplifier, true, false, true));
      }
   }

   private void setModifier(Player player, Attribute attribute, NamespacedKey key, double amount, boolean on) {
      AttributeInstance instance = player.getAttribute(attribute);
      if (instance != null) {
         AttributeModifier existing = null;

         for (AttributeModifier modifier : instance.getModifiers()) {
            if (key.equals(modifier.getKey())) {
               existing = modifier;
               break;
            }
         }

         if (on && existing == null) {
            instance.addTransientModifier(new AttributeModifier(key, amount, Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
         } else if (!on && existing != null) {
            instance.removeModifier(existing);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      Location to = event.getTo();
      if (to != null) {
         TheringssmppluginMod.Frozen state = this.frozen.get(player.getUniqueId());
         if (state != null && state.until > System.currentTimeMillis()) {
            Location hold = state.anchor.clone();
            hold.setYaw(to.getYaw());
            hold.setPitch(to.getPitch());
            event.setTo(hold);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onVelocity(PlayerVelocityEvent event) {
      TheringssmppluginMod.Frozen state = this.frozen.get(event.getPlayer().getUniqueId());
      if (state != null && state.until > System.currentTimeMillis()) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onTeleport(PlayerTeleportEvent event) {
      TheringssmppluginMod.Frozen state = this.frozen.get(event.getPlayer().getUniqueId());
      if (state != null && state.until > System.currentTimeMillis()) {
         if (event.getCause() == TeleportCause.ENDER_PEARL || event.getCause() == TeleportCause.CHORUS_FRUIT) {
            event.setCancelled(true);
         }
      }
   }

   private void leaveOldMinigameWorld(Player player) {
      try {
         String world = player.getWorld().getName();
         if (world.equals("springtrap_maze") || world.equals("fnaf_pizzeria")) {
            World main = Bukkit.getWorlds().get(0);
            Location home = player.getRespawnLocation();
            player.teleport(home != null && home.getWorld() != null && home.getWorld() != player.getWorld() ? home : main.getSpawnLocation());
            if (player.getGameMode() == GameMode.SPECTATOR || player.getGameMode() == GameMode.ADVENTURE) {
               player.setGameMode(Bukkit.getDefaultGameMode());
            }
         }
      } catch (Throwable ignored) {
      }
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      this.leaveOldMinigameWorld(event.getPlayer());
      this.restoreStuckHaunt(event.getPlayer());
      this.restoreStuckAbstraction(event.getPlayer());
      if (!event.getPlayer().isDead()) {
         this.restoreKeptRings(event.getPlayer());
      }

      this.refreshRings(event.getPlayer());
      UUID joinId = event.getPlayer().getUniqueId();
      this.later(() -> {
         Player joined = Bukkit.getPlayer(joinId);
         if (joined != null) {
            this.grantJoinRing(joined);
         }
      }, 20L);
   }

   private void grantJoinRing(Player player) {
      if (this.getConfig().getBoolean("join.grant-ring", true)) {
         for (ItemStack item : player.getInventory().getContents()) {
            if (this.ringOf(item) != null) {
               return;
            }
         }

         TheringssmppluginMod.Ring ring = TheringssmppluginMod.Ring.fromId(this.getConfig().getString("join.ring", "random"));
         if (ring == null || this.disabledRings.contains(ring)) {
            List<TheringssmppluginMod.Ring> pool = new ArrayList<>(normalRings());
            pool.removeAll(this.disabledRings);
            if (pool.isEmpty()) {
               return;
            }

            ring = pool.get(RANDOM.nextInt(pool.size()));
         }

         this.giveRing(player, ring, 1);
         player.sendMessage(Component.text("You were given the " + ring.displayName + "!", ring.color));
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      UUID id = event.getPlayer().getUniqueId();
      this.endEly(event.getPlayer());
      this.endSurf(event.getPlayer(), false);
      this.surfInput.remove(id);
      this.revokeDoubleJump(event.getPlayer());
      this.setModifier(event.getPlayer(), Attribute.ATTACK_SPEED, this.tideSwordKey, 0.0, false);
      this.cleanupTimeHarmony(event.getPlayer());
      this.clearWilt(event.getPlayer());
      this.bubbleUntil.remove(id);
      this.whirlpoolHeld.remove(id);
      this.frostUntil.remove(id);
      this.frostReadyAt.remove(id);
      this.bubblePool.remove(id);
      this.bubbleHits.remove(id);
      this.bubbleFullHits.remove(id);
      this.doubleJumpReadyAt.remove(id);
      this.elyReadyAt.remove(id);
      this.windSafeUntil.remove(id);
      this.releaseFrozen(id);
      this.procReadyAt.keySet().removeIf(k -> k.startsWith(id.toString()));
      this.floatyRespawn.remove(id);
      this.endHaunt(event.getPlayer(), false);
      this.titanSurgeFortuneCleanup(event.getPlayer());
      this.endRealm(id);
      this.clearBoulders(id);
      this.cleanupPomni(event.getPlayer());
      this.releaseTornadoHold(id);
      this.photoTicks.remove(id);
      this.throwReadyAt.remove(id);
      this.growReadyAt.remove(id);
      this.cooldowns.remove(id);
      this.ownedCache.remove(id);
      this.commandSignature.remove(id);
      this.keptRings.remove(id);
      this.deathNotices.remove(id);
      this.history.remove(id);
      this.markedUntil.remove(id);
      this.luckyUntil.remove(id);
      this.goldRushUntil.remove(id);
      this.disabledUntil.remove(id);
   }

   @EventHandler
   public void onUse(PlayerInteractEvent event) {
      if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
         EquipmentSlot hand = event.getHand();
         if (hand != null) {
            Player player = event.getPlayer();
            if (this.modeOf(player) == TheringssmppluginMod.Mode.CLICK) {
               TheringssmppluginMod.Ring mainRing = this.ringOf(player.getInventory().getItemInMainHand());
               TheringssmppluginMod.Ring ring;
               if (hand == EquipmentSlot.HAND) {
                  ring = mainRing;
               } else {
                  if (mainRing != null) {
                     return;
                  }

                  ring = this.ringOf(player.getInventory().getItemInOffHand());
               }

               if (ring != null) {
                  event.setCancelled(true);
                  if (player.isSneaking()) {
                     int next = this.selectedSlot(player, ring) % ABILITIES.get(ring).size() + 1;
                     player.getPersistentDataContainer().set(this.selectedAbilityKey(ring), PersistentDataType.INTEGER, next);
                     TheringssmppluginMod.Ability chosen = ABILITIES.get(ring).get(next - 1);
                     this.msg(player, "Selected: " + chosen.displayName + " (" + next + "/" + ABILITIES.get(ring).size() + ")", ring.color);
                     player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6F, 1.5F);
                  } else {
                     List<TheringssmppluginMod.Ability> listed = ABILITIES.get(ring);
                     TheringssmppluginMod.Ability picked = listed.get(Math.max(0, Math.min(listed.size() - 1, this.selectedSlot(player, ring) - 1)));
                     this.useAbility(player, this.slotOf(picked), ring);
                  }
               }
            }
         }
      }
   }

   private NamespacedKey selectedAbilityKey(TheringssmppluginMod.Ring ring) {
      return new NamespacedKey(this, "selected_ability_" + ring.id);
   }

   private int selectedSlot(Player player, TheringssmppluginMod.Ring ring) {
      Integer value = (Integer)player.getPersistentDataContainer().get(this.selectedAbilityKey(ring), PersistentDataType.INTEGER);
      return value != null && value >= 1 && value <= ABILITIES.get(ring).size() ? value : 1;
   }

   private void showAbilities(Player player) {
      EnumSet<TheringssmppluginMod.Ring> owned = this.refreshRings(player);
      if (owned.isEmpty()) {
         boolean carried = false;

         for (ItemStack item : player.getInventory().getContents()) {
            if (this.ringOf(item) != null) {
               carried = true;
            }
         }

         player.sendMessage(
            Component.text(
               this.offhandOnly && carried ? "Your ring only works in your offhand: hold it there (press F)." : "You don't have any rings.",
               NamedTextColor.GRAY
            )
         );
      } else {
         player.sendMessage(
            Component.text(
               "Control mode: " + (this.modeOf(player) == TheringssmppluginMod.Mode.CLICK ? "click" : "commands") + "  (change with /abilitymode)",
               NamedTextColor.DARK_GRAY
            )
         );

         for (TheringssmppluginMod.Ring ring : owned) {
            player.sendMessage(Component.text(ring.displayName, ring.color, new TextDecoration[]{TextDecoration.BOLD}));

            for (TheringssmppluginMod.Ability a : ABILITIES.get(ring)) {
               long left = this.remaining(player, a);
               player.sendMessage(
                  Component.text(
                     "  /ability "
                        + this.slotOf(a)
                        + " "
                        + ring.id
                        + "  -  "
                        + a.displayName
                        + (left > 0L ? String.format(" (%.0fs)", left / 1000.0) : " (ready)"),
                     left > 0L ? NamedTextColor.RED : NamedTextColor.GRAY
                  )
               );

               for (String line : this.wrap(a.description, 70)) {
                  player.sendMessage(Component.text("      " + line, NamedTextColor.DARK_GRAY));
               }
            }
         }
      }
   }

   private boolean cmdAbility(CommandSender sender, String[] args) {
      if (sender instanceof Player self) {
         if (args.length == 0 || args[0].equalsIgnoreCase("list") || args[0].equalsIgnoreCase("help")) {
            this.showAbilities(self);
            self.sendMessage(Component.text("Use /ability <number> (1-3).", NamedTextColor.YELLOW));
            return true;
         } else if (args[0].equalsIgnoreCase("mode")) {
            return this.cmdMode(sender, Arrays.copyOfRange(args, 1, args.length));
         } else if (!args[0].equalsIgnoreCase("ring")) {
            int slot;
            try {
               slot = Integer.parseInt(args[0]);
            } catch (NumberFormatException var6) {
               self.sendMessage(Component.text("Usage: /ability <1|2> [ring]", NamedTextColor.YELLOW));
               return true;
            }

            if (slot >= 1 && slot <= 4) {
               TheringssmppluginMod.Ring forced = null;
               if (args.length >= 2) {
                  forced = TheringssmppluginMod.Ring.fromId(args[1]);
                  if (forced == null) {
                     self.sendMessage(Component.text("Unknown ring. Rings: " + String.join(", ", this.ringIds()), NamedTextColor.RED));
                     return true;
                  }
               }

               this.useAbility(self, slot, forced);
               return true;
            } else {
               self.sendMessage(Component.text("Rings have abilities 1-3.", NamedTextColor.YELLOW));
               return true;
            }
         } else if (args.length >= 2 && TheringssmppluginMod.Ring.fromId(args[1]) != null) {
            TheringssmppluginMod.Ring ring = TheringssmppluginMod.Ring.fromId(args[1]);
            self.getPersistentDataContainer().set(this.selectedKey, PersistentDataType.STRING, ring.id);
            self.sendMessage(Component.text("Selected ring: " + ring.displayName + ". /ability <number> now uses it.", ring.color));
            return true;
         } else {
            self.sendMessage(Component.text("Usage: /ability ring <" + String.join("|", this.ringIds()) + ">", NamedTextColor.YELLOW));
            return true;
         }
      } else {
         sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
         return true;
      }
   }

   private TheringssmppluginMod.Ring resolveRing(Player player, EnumSet<TheringssmppluginMod.Ring> owned) {
      TheringssmppluginMod.Ring inHand = this.ringOf(player.getInventory().getItemInMainHand());
      if (inHand == null) {
         inHand = this.ringOf(player.getInventory().getItemInOffHand());
      }

      if (inHand != null) {
         return inHand;
      } else if (owned.size() == 1) {
         return owned.iterator().next();
      } else {
         String selected = (String)player.getPersistentDataContainer().get(this.selectedKey, PersistentDataType.STRING);
         TheringssmppluginMod.Ring chosen = selected == null ? null : TheringssmppluginMod.Ring.fromId(selected);
         return chosen != null && owned.contains(chosen) ? chosen : null;
      }
   }

   private void useAbility(Player player, int slot, TheringssmppluginMod.Ring forced) {
      if (this.isAbstracted(player)) {
         TheringssmppluginMod.Ability prevCtx = this.currentAbility;
         this.currentAbility = TheringssmppluginMod.Ability.ABSTRACTION;

         try {
            this.monsterAbility(player, slot);
         } finally {
            this.currentAbility = prevCtx;
         }
      } else {
         EnumSet<TheringssmppluginMod.Ring> owned = this.refreshRings(player);
         if (owned.isEmpty()) {
            this.msg(player, "You don't have a ring.", NamedTextColor.RED);
         } else {
            TheringssmppluginMod.Ring ring = forced != null ? forced : this.resolveRing(player, owned);
            if (ring == null) {
               player.sendMessage(
                  Component.text(
                     "You have several rings. Hold one, or use /ability " + slot + " <ring>, or pick one with /ability ring <ring>.", NamedTextColor.YELLOW
                  )
               );
            } else if (!owned.contains(ring)) {
               this.msg(player, "You don't have the " + ring.displayName + ".", NamedTextColor.RED);
            } else {
               TheringssmppluginMod.Ability ability = null;

               for (TheringssmppluginMod.Ability a : ABILITIES.get(ring)) {
                  if (this.slotOf(a) == slot) {
                     ability = a;
                  }
               }

               if (ability == null) {
                  this.msg(
                     player,
                     ABILITIES.get(ring).isEmpty()
                        ? ring.displayName + " has no abilities yet."
                        : ring.displayName + " only has " + ABILITIES.get(ring).size() + " abilities.",
                     NamedTextColor.RED
                  );
               } else if (!PsychicRing.preUse(this, player, ability)) {
                  if (ability == TheringssmppluginMod.Ability.ICE_WALK && this.iceWalkers.contains(player.getUniqueId())) {
                     this.iceWalkCancel.add(player.getUniqueId());
                  } else if (ability == TheringssmppluginMod.Ability.TIME_PRISON && this.prisonLocked.contains(player.getUniqueId())) {
                     this.prisonCancel.add(player.getUniqueId());
                  } else if (this.disabledRings.contains(ring)) {
                     this.msg(player, "The " + ring.displayName + " is turned off on this server.", NamedTextColor.RED);
                  } else if (!this.abilityEnabled(ability)) {
                     this.msg(player, ability.displayName + " is turned off on this server.", NamedTextColor.RED);
                  } else if (this.isDisabled(player)) {
                     long left = this.disabledUntil.get(player.getUniqueId()) - System.currentTimeMillis();
                     this.msg(player, String.format("Your rings are disabled (%.1fs)", left / 1000.0), NamedTextColor.RED);
                  } else if (this.frozen.containsKey(player.getUniqueId())) {
                     this.msg(player, "You can't use abilities while frozen!", NamedTextColor.RED);
                  } else if (ability == TheringssmppluginMod.Ability.EARTHQUAKE && this.hasBoulders(player)) {
                     this.msg(player, "Punch (left-click) to hurl the blocks!", NamedTextColor.DARK_GREEN);
                  } else {
                     long left = this.remaining(player, ability);
                     if (left > 0L) {
                        this.msg(player, String.format("%s recharging (%.1fs)", ability.displayName, left / 1000.0), NamedTextColor.RED);
                     } else {
                        this.currentAbility = ability;

                        boolean used;
                        try {
                           used = switch (ability) {
                              case ENTANGLE -> this.abilityEntangle(player);
                              case VINE_PULL -> this.abilityVinePull(player);
                              case EARTHQUAKE -> this.abilityEarthquake(player);
                              case FROST_PRISON -> this.abilityFrostPrison(player);
                              case ICE_WALK -> this.abilityIceWalk(player);
                              case ICE_AGE -> this.abilityIceAge(player);
                              case TIME_PRISON -> this.abilityTimePrison(player);
                              case TIME_STASIS -> this.abilityTimeStasis(player);
                              case THE_WORLD -> this.abilityTheWorld(player);
                              case NATURES_TOUCH -> this.abilityNaturesTouch(player);
                              case WILT -> this.abilityWilt(player);
                              case RING_OF_LIFE -> this.abilityRingOfLife(player);
                              case WHIRLPOOL -> this.abilityWhirlpool(player);
                              case BUBBLE_SHIELD -> this.abilityBubbleShield(player);
                              case TSUNAMI -> this.abilityTsunami(player);
                              case MINI_VOLCANO -> this.abilityMiniVolcano(player);
                              case FIRE_SHOT -> this.abilityFireShot(player);
                              case METEOR_FALL -> this.abilityMeteorFall(player);
                              case GUST -> this.abilityGust(player);
                              case WIND_DASH -> this.abilityWindDash(player);
                              case TORNADO -> this.abilityTornado(player);
                              case CURSE -> this.abilityCurse(player);
                              case HAUNT -> this.abilityHaunt(player);
                              case SPIRIT_REALM -> this.abilitySpiritRealm(player);
                              case HEAVY_LIFT -> this.abilityHeavyLift(player);
                              case PROTEIN_SHAKE -> this.abilityProteinShake(player);
                              case BONE_CRUSHER -> this.abilityBoneCrusher(player);
                              case QUICK_HANDS -> this.abilityQuickHands(player);
                              case FLASH_STEP -> this.abilityFlashStep(player);
                              case IM_FASTER -> this.abilityImFaster(player);
                              case EXP_THROW -> this.abilityExpThrow(player);
                              case DUMB_WAYS -> this.abilityDumbWays(player);
                              case GAMBLING_RUSH -> this.abilityGamblingRush(player);
                              case EXIT_DOOR -> this.abilityExitDoor(player);
                              case MAPLE_SYRUP -> this.abilityMapleSyrup(player);
                              case ABSTRACTION -> this.abilityAbstraction(player);
                              case PSYCHIC_GRASP -> PsychicRing.cast(this, player, ability);
                              case GRAVITATIONAL_ANNIHILATION -> PsychicRing.cast(this, player, ability);
                              case GOD_COMPLEX -> PsychicRing.cast(this, player, ability);
                              case SHADOWSTEP -> NewRings.cast(this, player, ability);
                              case VEIL_OF_NIGHT -> NewRings.cast(this, player, ability);
                              case ECLIPSE -> NewRings.cast(this, player, ability);
                              case VENOM_SPIT -> NewRings.cast(this, player, ability);
                              case TOXIC_CLOUD -> NewRings.cast(this, player, ability);
                              case PLAGUE -> NewRings.cast(this, player, ability);
                              case BLOOD_PACT -> NewRings.cast(this, player, ability);
                              case CRIMSON_LASH -> NewRings.cast(this, player, ability);
                              case BLOODMOON -> NewRings.cast(this, player, ability);
                              case SHARD_BARRIER -> NewRings.cast(this, player, ability);
                              case PRISM_BURST -> NewRings.cast(this, player, ability);
                              case DIAMOND_FORTRESS -> NewRings.cast(this, player, ability);
                              case RADIANT_FLASH -> NewRings.cast(this, player, ability);
                              case HEALING_LIGHT -> NewRings.cast(this, player, ability);
                              case SOLAR_ZENITH -> NewRings.cast(this, player, ability);
                           };
                        } finally {
                           this.currentAbility = null;
                        }

                        if (used) {
                           this.startCooldown(player, ability);
                           this.fxAbilityFlourish(player, ability);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private long remaining(Player player, TheringssmppluginMod.Ability ability) {
      Map<TheringssmppluginMod.Ability, Long> map = this.cooldowns.get(player.getUniqueId());
      if (map == null) {
         return 0L;
      } else {
         Long until = map.get(ability);
         return until == null ? 0L : Math.max(0L, until - System.currentTimeMillis());
      }
   }

   private double levelReduction(int level) {
      return this.energyCooldownReduction[Math.max(0, Math.min(this.energyCooldownReduction.length - 1, level))];
   }

   private double levelCooldownScale(Player player, TheringssmppluginMod.Ring ring) {
      EnumMap<TheringssmppluginMod.Ring, Integer> levels = this.ringLevels.get(player.getUniqueId());
      if (levels != null && !levels.isEmpty()) {
         EnumSet<TheringssmppluginMod.Ring> active = this.activeRings(player);
         double best = 0.0;
         if (ring != null) {
            Integer level = levels.get(ring);
            if (level != null && active.contains(ring)) {
               best = this.levelReduction(level);
            }
         } else {
            for (Entry<TheringssmppluginMod.Ring, Integer> entry : levels.entrySet()) {
               if (active.contains(entry.getKey())) {
                  best = Math.max(best, this.levelReduction(entry.getValue()));
               }
            }
         }

         return 1.0 - best / 100.0;
      } else {
         return 1.0;
      }
   }

   private long cd(Player player, long ms) {
      return this.noCooldown.contains(player.getUniqueId()) ? Math.min(ms, 100L) : Math.max(0L, Math.round(ms * this.levelCooldownScale(player, null)));
   }

   private void startCooldown(Player player, TheringssmppluginMod.Ability ability) {
      long length = this.noCooldown.contains(player.getUniqueId()) ? Math.min(100L, this.cooldownOf(ability)) : this.cooldownOf(ability);
      if (!this.noCooldown.contains(player.getUniqueId())) {
         length = Math.max(0L, Math.round(length * 1.0));
      }

      this.cooldowns
         .computeIfAbsent(player.getUniqueId(), k -> new EnumMap<>(TheringssmppluginMod.Ability.class))
         .put(ability, System.currentTimeMillis() + length);
   }

   double param(TheringssmppluginMod.Ability ability, String key, double def) {
      Double value = this.moveValues.get(ability.name() + "." + key);
      return value == null ? def : value;
   }

   private int paramInt(TheringssmppluginMod.Ability ability, String key, int def) {
      return (int)Math.round(this.param(ability, key, def));
   }

   double ringParam(TheringssmppluginMod.Ring ring, String key, double def) {
      Double value = this.moveValues.get("RING." + ring.name() + "." + key);
      return value == null ? def : value;
   }

   int ringParamInt(TheringssmppluginMod.Ring ring, String key, int def) {
      return (int)Math.round(this.ringParam(ring, key, def));
   }

   private static String num(double v) {
      return v == Math.rint(v) ? String.valueOf((long)v) : String.valueOf(Math.round(v * 100.0) / 100.0);
   }

   private TheringssmppluginMod.AbilitySettings st(TheringssmppluginMod.Ability ability) {
      return this.abilitySettings.computeIfAbsent(ability, k -> new TheringssmppluginMod.AbilitySettings());
   }

   private boolean abilityEnabled(TheringssmppluginMod.Ability ability) {
      return this.st(ability).enabled;
   }

   private long cooldownOf(TheringssmppluginMod.Ability ability) {
      TheringssmppluginMod.AbilitySettings set = this.st(ability);
      long base = set.cooldownMs >= 0L ? set.cooldownMs : ability.cooldownMs;
      return base == 0L ? 0L : Math.max(0L, Math.round(base * this.globalCooldown));
   }

   double heartsOf(TheringssmppluginMod.Ability ability) {
      double d = this.st(ability).damage;
      return d < 0.0 ? RingDamage.defaultHearts(this, ability) : d;
   }

   double damageMult(TheringssmppluginMod.Ability ability) {
      double stock = RingDamage.defaultHearts(this, ability);
      return stock <= 0.0 ? this.globalDamage : this.heartsOf(ability) / stock * this.globalDamage;
   }

   double durMult(TheringssmppluginMod.Ability ability) {
      return Math.max(0.05, this.st(ability).duration * this.globalDuration);
   }

   private int slotOf(TheringssmppluginMod.Ability ability) {
      int index = ABILITIES.get(ability.ring).indexOf(ability);
      return index < 0 ? ability.slot : index + 1;
   }

   private BukkitTask later(Runnable task, long delay) {
      TheringssmppluginMod.Ability ctx = this.currentAbility;
      long scaled = ctx == null ? delay : Math.round(delay * this.durMult(ctx));
      return Bukkit.getScheduler().runTaskLater(this, () -> {
         TheringssmppluginMod.Ability prev = this.currentAbility;
         this.currentAbility = ctx;

         try {
            task.run();
         } finally {
            this.currentAbility = prev;
         }
      }, Math.max(0L, scaled));
   }

   private void loadRingSettings() {
      FileConfiguration cfg = this.getConfig();
      this.globalDamage = cfg.isSet("ringsettings.global.damage")
         ? cfg.getDouble("ringsettings.global.damage")
         : (cfg.isSet("ringsettings.global.damage-hearts") ? cfg.getDouble("ringsettings.global.damage-hearts") / 3.0 : 1.0);
      this.globalCooldown = cfg.isSet("ringsettings.global.cooldown")
         ? cfg.getDouble("ringsettings.global.cooldown")
         : (cfg.isSet("ringsettings.global.cooldown-seconds") ? cfg.getDouble("ringsettings.global.cooldown-seconds") / 60.0 : 1.0);
      this.globalDamage = Math.max(0.0, Math.min(100.0, this.globalDamage));
      this.globalCooldown = Math.max(0.0, Math.min(100.0, this.globalCooldown));
      this.globalDuration = cfg.getDouble("ringsettings.global.duration", 1.0);
      this.particleIntensity = Math.max(0.0, Math.min(1.0, cfg.getDouble("ringsettings.global.particles", 1.0)));
      this.liteFx = cfg.getBoolean("ringsettings.global.lite-effects", true);
      this.particleCap = Math.max(4, Math.min(500, cfg.getInt("ringsettings.global.particle-cap", 32)));
      this.energyCooldownReduction = (double[])DEFAULT_ENERGY_COOLDOWN_REDUCTION.clone();
      List<Double> reductions = cfg.getDoubleList("ringsettings.energy.cooldown-reduction");

      for (int i = 0; i < this.energyCooldownReduction.length && i < reductions.size(); i++) {
         this.energyCooldownReduction[i] = Math.max(0.0, Math.min(95.0, reductions.get(i)));
      }

      this.offhandOnly = cfg.getBoolean("rings.offhand-only", true);
      DISABLED_COMMANDS.clear();

      for (String name : cfg.getStringList("ringsettings.commands-disabled")) {
         DISABLED_COMMANDS.add(name.toLowerCase(Locale.ROOT));
      }

      for (TheringssmppluginMod.RecipeDef def : this.recipes.values()) {
         String base = "recipes." + def.id + ".";
         def.enabled = cfg.getBoolean(base + "enabled", def.enabled);
         def.amount = Math.max(1, Math.min(64, cfg.getInt(base + "amount", def.amount)));
         List<String> grid = cfg.getStringList(base + "grid");
         if (grid.size() == 9) {
            for (int i = 0; i < 9; i++) {
               def.grid[i] = grid.get(i);
            }
         }
      }

      this.registerRecipes();
      this.energyMaxStack = Math.max(1, Math.min(99, cfg.getInt("ringsettings.energy.max-stack", 16)));
      this.energyDropOnDeath = cfg.getBoolean("ringsettings.energy.drop-on-death", true);
      this.energyDropAmount = Math.max(0, Math.min(64, cfg.getInt("ringsettings.energy.drop-amount", 1)));
      this.disabledRings.clear();

      for (TheringssmppluginMod.Ring ring : TheringssmppluginMod.Ring.values()) {
         if (!cfg.getBoolean("ringsettings.rings." + ring.id + ".enabled", true)) {
            this.disabledRings.add(ring);
         }

         List<String> order = cfg.getStringList("ringsettings.order." + ring.id);
         if (!order.isEmpty()) {
            List<TheringssmppluginMod.Ability> list = ABILITIES.get(ring);
            list.sort(Comparator.comparingInt(a -> {
               int ix = order.indexOf(a.name());
               return ix < 0 ? 1000 + a.slot : ix;
            }));
         }
      }

      for (TheringssmppluginMod.Ability ability : TheringssmppluginMod.Ability.values()) {
         String base = "ringsettings.abilities." + ability.name() + ".";
         TheringssmppluginMod.AbilitySettings set = this.st(ability);
         set.enabled = cfg.getBoolean(base + "enabled", true);
         set.cooldownMs = cfg.getLong(base + "cooldown", -1L);
         set.damage = cfg.isSet(base + "damage-hearts")
            ? cfg.getDouble(base + "damage-hearts")
            : (cfg.isSet(base + "damage") ? cfg.getDouble(base + "damage") * 3.0 : -1.0);
         set.duration = cfg.getDouble(base + "duration", 1.0);
      }

      this.moveValues.clear();

      for (Entry<TheringssmppluginMod.Ability, List<TheringssmppluginMod.MoveParam>> entry : MOVE_PARAMS.entrySet()) {
         for (TheringssmppluginMod.MoveParam mp : entry.getValue()) {
            String path = "ringsettings.abilities." + entry.getKey().name() + ".params." + mp.key();
            if (cfg.isSet(path)) {
               this.moveValues.put(entry.getKey().name() + "." + mp.key(), cfg.getDouble(path));
            }
         }
      }

      for (Entry<TheringssmppluginMod.Ring, List<TheringssmppluginMod.MoveParam>> entry : RING_PARAMS.entrySet()) {
         for (TheringssmppluginMod.MoveParam mpx : entry.getValue()) {
            String path = "ringsettings.rings." + entry.getKey().id + ".params." + mpx.key();
            if (cfg.isSet(path)) {
               this.moveValues.put("RING." + entry.getKey().name() + "." + mpx.key(), cfg.getDouble(path));
            }
         }
      }
   }

   private void saveRingSettings() {
      FileConfiguration cfg = this.getConfig();
      cfg.set("ringsettings.global.damage", this.globalDamage);
      cfg.set("ringsettings.global.cooldown", this.globalCooldown);
      cfg.set("ringsettings.global.damage-hearts", null);
      cfg.set("ringsettings.global.cooldown-seconds", null);
      cfg.set("ringsettings.global.duration", this.globalDuration);
      cfg.set("ringsettings.global.particles", this.particleIntensity);
      cfg.set("ringsettings.global.lite-effects", this.liteFx);
      cfg.set("ringsettings.global.particle-cap", this.particleCap);
      List<Double> reductionList = new ArrayList<>();

      for (double value : this.energyCooldownReduction) {
         reductionList.add(value);
      }

      cfg.set("ringsettings.energy.cooldown-reduction", reductionList);
      cfg.set("rings.offhand-only", this.offhandOnly);
      cfg.set("ringsettings.commands-disabled", new ArrayList<>(DISABLED_COMMANDS));

      for (TheringssmppluginMod.RecipeDef def : this.recipes.values()) {
         String base = "recipes." + def.id + ".";
         cfg.set(base + "enabled", def.enabled);
         cfg.set(base + "amount", def.amount);
         cfg.set(base + "grid", new ArrayList<>(Arrays.asList(def.grid)));
      }

      cfg.set("ringsettings.energy.max-stack", this.energyMaxStack);
      cfg.set("ringsettings.energy.drop-on-death", this.energyDropOnDeath);
      cfg.set("ringsettings.energy.drop-amount", this.energyDropAmount);
      cfg.set("ringsettings.energy.drop-on-level-loss", null);

      for (TheringssmppluginMod.Ring ring : TheringssmppluginMod.Ring.values()) {
         cfg.set("ringsettings.rings." + ring.id + ".enabled", this.disabledRings.contains(ring) ? false : null);
         List<String> order = new ArrayList<>();

         for (TheringssmppluginMod.Ability a : ABILITIES.get(ring)) {
            order.add(a.name());
         }

         cfg.set("ringsettings.order." + ring.id, order);
      }

      for (TheringssmppluginMod.Ability ability : TheringssmppluginMod.Ability.values()) {
         TheringssmppluginMod.AbilitySettings set = this.st(ability);
         String base = "ringsettings.abilities." + ability.name() + ".";
         cfg.set(base + "enabled", set.enabled ? null : false);
         cfg.set(base + "cooldown", set.cooldownMs < 0L ? null : set.cooldownMs);
         cfg.set(base + "damage-hearts", set.damage < 0.0 ? null : set.damage);
         cfg.set(base + "damage", null);
         cfg.set(base + "duration", set.duration == 1.0 ? null : set.duration);
      }

      for (Entry<TheringssmppluginMod.Ability, List<TheringssmppluginMod.MoveParam>> entry : MOVE_PARAMS.entrySet()) {
         for (TheringssmppluginMod.MoveParam mp : entry.getValue()) {
            cfg.set("ringsettings.abilities." + entry.getKey().name() + ".params." + mp.key(), this.moveValues.get(entry.getKey().name() + "." + mp.key()));
         }
      }

      for (Entry<TheringssmppluginMod.Ring, List<TheringssmppluginMod.MoveParam>> entry : RING_PARAMS.entrySet()) {
         for (TheringssmppluginMod.MoveParam mp : entry.getValue()) {
            cfg.set("ringsettings.rings." + entry.getKey().id + ".params." + mp.key(), this.moveValues.get("RING." + entry.getKey().name() + "." + mp.key()));
         }
      }

      this.saveConfig();
   }

   void abilityDamage(Player owner, LivingEntity target, double amount, TheringssmppluginMod.Ability ability) {
      TheringssmppluginMod.Ability prev = this.currentAbility;
      if (ability != null) {
         this.currentAbility = ability;
      }

      try {
         this.abilityDamage(owner, target, amount);
      } finally {
         this.currentAbility = prev;
      }
   }

   void abilityDamage(Player owner, LivingEntity target, double amount) {
      if (!RingDamage.isProtected(target)) {
         amount = RingDamage.scale(this, amount, this.currentAbility);
         this.inAbilityDamage = true;

         try {
            RingDamage.begin(this, target, amount, this.currentAbility);
            DamageSource source = DamageSource.builder(DamageType.INDIRECT_MAGIC).withCausingEntity(owner).withDirectEntity(owner).build();
            target.damage(amount, source);
            RingDamage.end();
         } finally {
            this.inAbilityDamage = false;
         }

         if (!this.wiltMarks.isEmpty()) {
            this.applyWiltLock(owner, target);
         }
      }
   }

   private boolean rollProc(Player player, String key, double chance, double cap, long cooldownMs) {
      String[] pp = PROC_PARAMS.get(key);
      if (pp != null) {
         TheringssmppluginMod.Ring procRing = TheringssmppluginMod.Ring.valueOf(pp[0]);
         chance = this.ringParam(procRing, pp[1], chance * 100.0) / 100.0;
         cooldownMs = Math.round(this.ringParam(procRing, pp[2], cooldownMs / 1000.0) * 1000.0);
         cap = 1.0;
      }

      String k = player.getUniqueId() + ":" + key;
      long now = System.currentTimeMillis();
      if (this.procReadyAt.getOrDefault(k, 0L) > now) {
         return false;
      } else if (RANDOM.nextDouble() >= Math.min(chance, cap)) {
         return false;
      } else {
         this.procReadyAt.put(k, now + this.cd(player, cooldownMs));
         return true;
      }
   }

   private boolean rollProc(Player player, String key, double chance) {
      return this.rollProc(player, key, chance, 0.05, 5000L);
   }

   private void heal(Player player, double amount) {
      AttributeInstance attribute = player.getAttribute(Attribute.MAX_HEALTH);
      double max = attribute != null ? attribute.getValue() : 20.0;
      player.setHealth(Math.min(max, player.getHealth() + amount));
   }

   void msg(Player player, String text, NamedTextColor color) {
      player.sendActionBar(Component.text(text, color));
   }

   private void timed(final int period, final int duration, final IntPredicate body) {
      final TheringssmppluginMod.Ability ctx = this.currentAbility;
      final double mult = ctx == null ? 1.0 : this.durMult(ctx);
      final int generation = this.moveGeneration;
      (new BukkitRunnable() {
         int real = 0;
         int next = 0;

         public void run() {
            TheringssmppluginMod.Ability prev = TheringssmppluginMod.this.currentAbility;
            TheringssmppluginMod.this.currentAbility = ctx;

            try {
               if (generation != TheringssmppluginMod.this.moveGeneration) {
                  int last = Math.max(0, duration - period);
                  if (this.next <= last) {
                     try {
                        body.test(last);
                     } catch (RuntimeException var7) {
                        TheringssmppluginMod.this.getLogger().warning("Stopping a move early failed: " + var7);
                     }
                  }

                  this.cancel();
               } else {
                  for (double virtual = this.real / mult; this.next <= virtual; this.next = this.next + period) {
                     if (this.next >= duration || !body.test(this.next)) {
                        this.cancel();
                        return;
                     }
                  }

                  this.real = this.real + period;
               }
            } finally {
               TheringssmppluginMod.this.currentAbility = prev;
            }
         }
      }).runTaskTimer(this, 0L, period);
   }

   private void dust(Location loc, Color color, int count, double spread) {
      this.emitParticle(loc.getWorld(), Particle.DUST, loc, count, spread, spread, spread, 0.0, new DustOptions(color, 1.3F));
   }

   private void circle(Location center, double radius, Color color) {
      DustOptions options = new DustOptions(color, 1.3F);
      int points = (int)Math.max(24.0, radius * 8.0);

      for (int i = 0; i < points; i++) {
         double angle = i * Math.PI * 2.0 / points;
         this.emitParticle(
            center.getWorld(), Particle.DUST, center.clone().add(Math.cos(angle) * radius, 0.15, Math.sin(angle) * radius), 1, 0.0, 0.0, 0.0, 0.0, options
         );
      }
   }

   private void shockRing(Location center, double radius, Color color) {
      this.timed(1, 8, age -> {
         this.circle(center, radius * (age + 1) / 8.0, color);
         return true;
      });
   }

   private void dustLine(Location a, Location b, Color color) {
      World world = a.getWorld();
      Vector delta = b.toVector().subtract(a.toVector());
      double length = delta.length();
      if (!(length < 0.01)) {
         delta.normalize();
         DustOptions options = new DustOptions(color, 1.2F);

         for (double d = 0.0; d <= length; d += 0.4) {
            this.emitParticle(world, Particle.DUST, a.clone().add(delta.clone().multiply(d)), 1, 0.03, 0.03, 0.03, 0.0, options);
         }
      }
   }

   private void sparkLine(Location a, Location b) {
      World world = a.getWorld();
      Vector delta = b.toVector().subtract(a.toVector());
      double length = delta.length();
      if (!(length < 0.01)) {
         Vector dir = delta.clone().normalize();
         Vector perp = dir.clone().crossProduct(new Vector(0, 1, 0));
         if (perp.lengthSquared() < 0.01) {
            perp = new Vector(1, 0, 0);
         }

         perp.normalize();
         Vector perp2 = dir.clone().crossProduct(perp).normalize();
         DustOptions glow = new DustOptions(TheringssmppluginMod.Ring.SURGE.dust, 1.6F);
         DustOptions core = new DustOptions(Color.WHITE, 1.0F);
         double jitter = Math.min(0.5, 0.15 + length * 0.02);
         Location prev = a.clone();

         for (double d = 0.8; d <= length + 0.8; d += 0.8) {
            Location next;
            if (d >= length) {
               next = b.clone();
            } else {
               next = a.clone()
                  .add(dir.clone().multiply(d))
                  .add(perp.clone().multiply((RANDOM.nextDouble() - 0.5) * 2.0 * jitter))
                  .add(perp2.clone().multiply((RANDOM.nextDouble() - 0.5) * 2.0 * jitter));
            }

            Vector seg = next.toVector().subtract(prev.toVector());
            double segLen = seg.length();
            if (segLen > 0.01) {
               seg.normalize();

               for (double s = 0.0; s <= segLen; s += 0.25) {
                  Location p = prev.clone().add(seg.clone().multiply(s));
                  this.emitParticle(world, Particle.DUST, p, 1, 0.02, 0.02, 0.02, 0.0, glow);
                  this.emitParticle(world, Particle.DUST, p, 1, 0.0, 0.0, 0.0, 0.0, core);
               }

               this.emitParticle(world, Particle.ELECTRIC_SPARK, next, 2, 0.1, 0.1, 0.1, 0.05);
            }

            prev = next;
            if (d >= length) {
               break;
            }
         }

         this.emitParticle(world, Particle.END_ROD, b, 6, 0.15, 0.15, 0.15, 0.05);
      }
   }

   private void skyBolt(Location ground) {
      Location top = ground.clone().add(RANDOM.nextDouble() * 3.0 - 1.5, 14.0, RANDOM.nextDouble() * 3.0 - 1.5);
      this.sparkLine(top, ground);
      World world = ground.getWorld();
      this.emitParticle(world, Particle.ELECTRIC_SPARK, ground, 40, 0.5, 0.2, 0.5, 0.4);
      this.emitParticle(world, Particle.END_ROD, ground.clone().add(0.0, 0.3, 0.0), 10, 0.3, 0.3, 0.3, 0.1);
      this.circle(ground, 1.5, TheringssmppluginMod.Ring.SURGE.dust);
   }

   private boolean isSafeSpot(Location l) {
      Block feet = l.getBlock();
      Block head = feet.getRelative(0, 1, 0);
      return feet.isPassable() && head.isPassable() && feet.getType() != Material.LAVA && head.getType() != Material.LAVA;
   }

   private Location findSafeNear(Location base, int maxUp) {
      World world = base.getWorld();

      for (int dy = 0; dy <= maxUp; dy++) {
         Location l = base.clone().add(0.0, dy, 0.0);
         if (l.getY() >= world.getMaxHeight() - 1) {
            break;
         }

         if (this.isSafeSpot(l)) {
            return l;
         }
      }

      return null;
   }

   private Location aimPoint(Player player, double range) {
      Location eye = player.getEyeLocation();
      World world = player.getWorld();
      RayTraceResult result = world.rayTrace(eye, eye.getDirection(), range, FluidCollisionMode.NEVER, true, 0.6, e -> this.isEnemy(player, e));
      if (result != null && result.getHitEntity() != null) {
         return result.getHitEntity().getLocation();
      } else {
         return result != null && result.getHitPosition() != null
            ? result.getHitPosition().toLocation(world)
            : eye.clone().add(eye.getDirection().multiply(range / 2.0));
      }
   }

   private Location groundAt(Location loc) {
      World world = loc.getWorld();
      RayTraceResult result = world.rayTraceBlocks(loc.clone().add(0.0, 2.0, 0.0), new Vector(0, -1, 0), 40.0, FluidCollisionMode.NEVER, true);
      return result != null && result.getHitPosition() != null ? result.getHitPosition().toLocation(world).add(0.0, 0.1, 0.0) : loc.clone();
   }

   private List<LivingEntity> targetsAround(Player owner, Location center, double radius, int cap) {
      List<LivingEntity> list = this.enemiesNear(owner, center, radius);
      list.sort((a, b) -> Double.compare(a.getLocation().distanceSquared(center), b.getLocation().distanceSquared(center)));
      return new ArrayList<>(list.subList(0, Math.min(cap, list.size())));
   }

   private void repairGear(Player player, int amount) {
      ItemStack[] armor = player.getInventory().getArmorContents();

      for (ItemStack piece : armor) {
         this.repairItem(piece, amount);
      }

      player.getInventory().setArmorContents(armor);
      ItemStack hand = player.getInventory().getItemInMainHand();
      this.repairItem(hand, amount);
      player.getInventory().setItemInMainHand(hand);
      ItemStack off = player.getInventory().getItemInOffHand();
      this.repairItem(off, amount);
      player.getInventory().setItemInOffHand(off);
   }

   private void repairItem(ItemStack item, int amount) {
      if (item != null && item.getType() != Material.AIR && item.hasItemMeta()) {
         if (item.getItemMeta() instanceof Damageable meta && meta.hasDamage()) {
            meta.setDamage(Math.max(0, meta.getDamage() - amount));
            item.setItemMeta(meta);
         }
      }
   }

   void freeze(LivingEntity target, int ticks, Color color, boolean ice) {
      if (!PsychicRing.immune(target)) {
         UUID id = target.getUniqueId();
         long end = System.currentTimeMillis() + ticks * 50L;
         TheringssmppluginMod.Frozen existing = this.frozen.get(id);
         if (existing != null) {
            existing.until = Math.max(existing.until, end);
         } else {
            this.frozen.put(id, new TheringssmppluginMod.Frozen(target, target.getLocation().clone(), target.hasAI(), target.hasGravity(), end, color, ice));
            target.setGravity(false);
            if (!(target instanceof Player)) {
               target.setAI(false);
            }

            target.setVelocity(new Vector(0, 0, 0));
            if (target instanceof Player victim) {
               victim.sendActionBar(Component.text("You are frozen in place!", NamedTextColor.RED));
            }

            if (this.frozenTask == null) {
               this.frozenTask = (new BukkitRunnable() {
                  int age = 0;

                  public void run() {
                     TheringssmppluginMod.this.tickFrozen(this.age++);
                  }
               }).runTaskTimer(this, 0L, 1L);
            }
         }
      }
   }

   private void tickFrozen(int age) {
      long now = System.currentTimeMillis();

      for (TheringssmppluginMod.Frozen f : new ArrayList<>(this.frozen.values())) {
         LivingEntity e = f.entity;
         if (f.until > now && e.isValid() && !e.isDead()) {
            e.setVelocity(new Vector(0, 0, 0));
            Location current = e.getLocation();
            if (!current.getWorld().equals(f.anchor.getWorld()) || current.distanceSquared(f.anchor) > 4.0E-4) {
               Location pin = f.anchor.clone();
               pin.setYaw(current.getYaw());
               pin.setPitch(current.getPitch());
               e.teleport(pin);
            }

            if (f.ice) {
               e.setFreezeTicks(e.getMaxFreezeTicks());
            }

            if (age % 4 == 0 && f.color != null) {
               this.cage(f.anchor, e.getHeight(), f.color);
            }
         } else {
            this.releaseFrozen(e.getUniqueId());
         }
      }

      if (this.frozen.isEmpty() && this.frozenTask != null) {
         this.frozenTask.cancel();
         this.frozenTask = null;
      }
   }

   void releaseFrozen(UUID id) {
      TheringssmppluginMod.Frozen f = this.frozen.remove(id);
      if (f != null) {
         if (f.entity instanceof Player) {
            f.entity.setGravity(true);
         } else if (f.entity.isValid()) {
            f.entity.setGravity(f.hadGravity);
            f.entity.setAI(f.hadAI);
         }
      }
   }

   private void cage(Location feet, double height, Color color) {
      DustOptions options = new DustOptions(color, 1.1F);

      for (int i = 0; i < 6; i++) {
         double angle = i * Math.PI * 2.0 / 6.0;

         for (double h = 0.0; h <= height; h += 0.5) {
            this.emitParticle(feet.getWorld(), Particle.DUST, feet.clone().add(Math.cos(angle) * 0.7, h, Math.sin(angle) * 0.7), 1, 0.0, 0.0, 0.0, 0.0, options);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onVerdantHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
         if (this.activeRings(attacker).contains(TheringssmppluginMod.Ring.VERDANT) && !this.isFriend(attacker, victim)) {
            if (this.rollProc(attacker, "verdant", 0.05)) {
               victim.addPotionEffect(
                  new PotionEffect(
                     PotionEffectType.POISON,
                     (int)Math.round(this.ringParam(TheringssmppluginMod.Ring.VERDANT, "poisonSeconds", 2.0) * 20.0),
                     0,
                     true,
                     true,
                     true
                  )
               );
               this.emitParticle(victim.getWorld(), Particle.HAPPY_VILLAGER, victim.getLocation().add(0.0, 1.0, 0.0), 12, 0.3, 0.5, 0.3, 0.0);
            }
         }
      }
   }

   @EventHandler
   public void onVerdantSneak(PlayerToggleSneakEvent event) {
      Player player = event.getPlayer();
      if (event.isSneaking() && this.activeRings(player).contains(TheringssmppluginMod.Ring.VERDANT) && player.getGameMode() != GameMode.SPECTATOR) {
         long now = System.currentTimeMillis();
         long readyAt = this.growReadyAt.getOrDefault(player.getUniqueId(), 0L);
         if (readyAt > now) {
            this.msg(player, "Tall grass is recharging (" + (readyAt - now + 999L) / 1000L + "s)", NamedTextColor.DARK_GREEN);
         } else {
            this.growReadyAt
               .put(player.getUniqueId(), now + this.cd(player, Math.round(this.ringParam(TheringssmppluginMod.Ring.VERDANT, "growCooldown", 10.0) * 1000.0)));
            World world = player.getWorld();
            Location base = player.getLocation();
            int grown = 0;

            for (int dx = -3; dx <= 3 && grown < 10; dx++) {
               for (int dz = -3; dz <= 3 && grown < 10; dz++) {
                  if (dx * dx + dz * dz <= 9 && (dx != 0 || dz != 0) && RANDOM.nextInt(3) == 0) {
                     for (int dy = 1; dy >= -2; dy--) {
                        Block ground = world.getBlockAt(base.getBlockX() + dx, base.getBlockY() + dy, base.getBlockZ() + dz);
                        if (GRASSY.contains(ground.getType())) {
                           Block low = ground.getRelative(BlockFace.UP);
                           Block high = low.getRelative(BlockFace.UP);
                           if (low.getType().isAir() && high.getType().isAir()) {
                              Bisected bottom = (Bisected)Material.TALL_GRASS.createBlockData();
                              bottom.setHalf(Half.BOTTOM);
                              Bisected top = (Bisected)Material.TALL_GRASS.createBlockData();
                              top.setHalf(Half.TOP);
                              low.setBlockData(bottom, false);
                              high.setBlockData(top, false);
                              this.emitParticle(world, Particle.HAPPY_VILLAGER, low.getLocation().add(0.5, 0.6, 0.5), 4, 0.3, 0.3, 0.3, 0.0);
                              grown++;
                           }
                           break;
                        }
                     }
                  }
               }
            }

            if (grown > 0) {
               world.playSound(base, Sound.BLOCK_GRASS_PLACE, 1.0F, 0.8F);
            }
         }
      }
   }

   private void punchThrow(Player player) {
      if (this.hasBoulders(player) && this.activeRings(player).contains(TheringssmppluginMod.Ring.VERDANT)) {
         long now = System.currentTimeMillis();
         if (this.throwReadyAt.getOrDefault(player.getUniqueId(), 0L) <= now) {
            this.throwReadyAt.put(player.getUniqueId(), now + this.cd(player, 350L));
            this.throwBoulder(player);
         }
      }
   }

   @EventHandler
   public void onVerdantPunch(PlayerInteractEvent event) {
      if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
         Player player = event.getPlayer();
         if (this.hasBoulders(player) && this.activeRings(player).contains(TheringssmppluginMod.Ring.VERDANT)) {
            if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
               event.setCancelled(true);
            }

            this.punchThrow(player);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onVerdantPunchHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player player) {
         this.punchThrow(player);
      }
   }

   private void photosynthesis(Player player) {
      World world = player.getWorld();
      if (world.getEnvironment() == Environment.NORMAL && world.getTime() < 12000L && !world.hasStorm()) {
         if (player.getEyeLocation().getBlock().getLightFromSky() >= 15) {
            int count = this.photoTicks.merge(player.getUniqueId(), 1, Integer::sum);
            if (count % 2 == 0) {
               ItemStack[] armor = player.getInventory().getArmorContents();
               boolean mended = false;

               for (ItemStack piece : armor) {
                  if (piece != null && piece.getType() != Material.AIR && piece.getItemMeta() instanceof Damageable meta && meta.hasDamage()) {
                     meta.setDamage(Math.max(0, meta.getDamage() - 1));
                     piece.setItemMeta(meta);
                     mended = true;
                  }
               }

               if (mended) {
                  player.getInventory().setArmorContents(armor);
                  this.emitParticle(world, Particle.HAPPY_VILLAGER, player.getLocation().add(0.0, 1.0, 0.0), 2, 0.3, 0.5, 0.3, 0.0);
               }
            }
         }
      }
   }

   private BlockData vineBlock() {
      MultipleFacing vine = (MultipleFacing)Material.VINE.createBlockData();
      vine.setFace(BlockFace.SOUTH, true);
      return vine;
   }

   private BlockDisplay vineRibbon(Location at) {
      Location spawnAt = at.clone();
      spawnAt.setYaw(0.0F);
      spawnAt.setPitch(0.0F);
      BlockDisplay ribbon = (BlockDisplay)at.getWorld().spawn(spawnAt, BlockDisplay.class, e -> {
         e.setBlock(this.vineBlock());
         e.setPersistent(false);
         e.setBrightness(new Brightness(13, 13));
         e.setTeleportDuration(1);
         e.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(0.01F, 0.01F, 0.01F), new Quaternionf()));
      });
      this.effectEntities.add(ribbon);
      return ribbon;
   }

   private static void poseRibbon(BlockDisplay ribbon, Vector dir, Vector face, float length, float width, float lift, int ticks) {
      Vector d = dir.clone().normalize();
      Vector n = face.clone().subtract(d.clone().multiply(face.dot(d)));
      if (n.lengthSquared() < 1.0E-4) {
         n = Math.abs(d.getY()) > 0.9 ? new Vector(1, 0, 0) : new Vector(0, 1, 0);
      }

      n.normalize();
      Vector3f dirF = new Vector3f((float)d.getX(), (float)d.getY(), (float)d.getZ());
      Vector3f normalF = new Vector3f((float)n.getX(), (float)n.getY(), (float)n.getZ());
      Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), dirF);
      Vector3f flatNow = rotation.transform(new Vector3f(0.0F, 0.0F, 1.0F));
      float twist = (float)Math.atan2(dirF.dot(flatNow.cross(normalF, new Vector3f())), flatNow.dot(normalF));
      rotation = new Quaternionf().rotationAxis(twist, dirF.x, dirF.y, dirF.z).mul(rotation);
      Vector3f translation = new Vector3f(-width / 2.0F, 0.0F, -0.95F + lift);
      rotation.transform(translation);
      ribbon.setInterpolationDelay(0);
      ribbon.setInterpolationDuration(ticks);
      ribbon.setTransformation(new Transformation(translation, rotation, new Vector3f(width, length, 1.0F), new Quaternionf()));
   }

   private void layVine(List<BlockDisplay> ribbons, Location a, Location b, float width, int ticks) {
      while (ribbons.size() < 4) {
         ribbons.add(this.vineRibbon(a));
      }

      Vector delta = b.toVector().subtract(a.toVector());
      double length = delta.length();
      if (!(length < 0.05)) {
         Vector across = delta.clone().crossProduct(new Vector(0, 1, 0));
         if (across.lengthSquared() < 1.0E-4) {
            across = new Vector(1, 0, 0);
         }

         across.normalize();
         Vector[] faces = new Vector[]{new Vector(0, 1, 0), new Vector(0, -1, 0), across, across.clone().multiply(-1)};

         for (int k = 0; k < 4; k++) {
            BlockDisplay ribbon = ribbons.get(k);
            if (ribbon.isValid()) {
               Location at = a.clone();
               at.setYaw(0.0F);
               at.setPitch(0.0F);
               ribbon.teleport(at);
               poseRibbon(ribbon, delta, faces[k], (float)length, width, 0.01F, ticks);
            }
         }
      }
   }

   private void clearVine(List<BlockDisplay> ribbons, int ticks) {
      for (BlockDisplay ribbon : new ArrayList<>(ribbons)) {
         if (ribbon.isValid()) {
            Transformation t = ribbon.getTransformation();
            ribbon.setInterpolationDelay(0);
            ribbon.setInterpolationDuration(ticks);
            ribbon.setTransformation(new Transformation(t.getTranslation(), t.getLeftRotation(), new Vector3f(0.01F, 0.01F, 1.0F), t.getRightRotation()));
         }

         this.later(() -> {
            ribbon.remove();
            this.effectEntities.remove(ribbon);
         }, ticks + 2L);
      }

      ribbons.clear();
   }

   private boolean abilityEntangle(Player player) {
      Location aim = this.aimPoint(player, 30.0);
      List<LivingEntity> targets = this.targetsAround(player, aim, 4.0, this.paramInt(TheringssmppluginMod.Ability.ENTANGLE, "targets", 3));
      if (targets.isEmpty()) {
         this.msg(player, "No enemies there.", NamedTextColor.RED);
         return false;
      } else {
         for (LivingEntity target : targets) {
            this.freeze(target, 60, TheringssmppluginMod.Ring.VERDANT.dust, false);
            List<BlockDisplay> sheets = new ArrayList<>();
            float height = (float)target.getHeight() + 0.4F;
            Location root = target.getLocation().clone();
            root.setYaw(0.0F);
            root.setPitch(0.0F);
            int count = 6;

            for (int i = 0; i < 12; i++) {
               sheets.add(this.vineRibbon(root));
            }

            Runnable cleanup = () -> this.clearVine(sheets, 8);
            this.later(cleanup, 62L);
            this.timed(
               2,
               60,
               age -> {
                  if (target.isValid() && !target.isDead()) {
                     double grow = Math.min(1.0, (age + 2) / 10.0);

                     for (int j = 0; j < sheets.size(); j++) {
                        BlockDisplay sheet = sheets.get(j);
                        if (sheet.isValid()) {
                           int i = j / 2;
                           boolean outer = j % 2 == 0;
                           double angle = i * Math.PI * 2.0 / 6.0;
                           Vector out = new Vector(Math.cos(angle), 0.0, Math.sin(angle));
                           double lean = 0.15 + 0.1 * Math.sin(age * 0.2 + i);
                           sheet.teleport(root.clone().add(out.clone().multiply(0.6)));
                           poseRibbon(
                              sheet,
                              new Vector(-out.getX() * lean, 1.0, -out.getZ() * lean),
                              outer ? out : out.clone().multiply(-1),
                              (float)(height * grow * (0.85 + 0.15 * (i % 2))),
                              0.9F,
                              0.01F,
                              2
                           );
                        }
                     }

                     return true;
                  } else {
                     cleanup.run();
                     return false;
                  }
               }
            );
         }

         player.getWorld().playSound(player.getLocation(), Sound.BLOCK_GRASS_BREAK, 1.5F, 0.6F);
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_EVOKER_CAST_SPELL, 1.0F, 1.2F);
         this.msg(player, "Entangled " + targets.size() + (targets.size() == 1 ? " enemy" : " enemies") + " for 3s", NamedTextColor.DARK_GREEN);
         return true;
      }
   }

   private boolean abilityVinePull(Player player) {
      Location eye = player.getEyeLocation();
      World world = player.getWorld();
      double grappleRange = this.param(TheringssmppluginMod.Ability.VINE_PULL, "grappleRange", 25.0);
      double pullReach = this.param(TheringssmppluginMod.Ability.VINE_PULL, "pullRange", 15.0);
      RayTraceResult hit = world.rayTrace(eye, eye.getDirection(), grappleRange, FluidCollisionMode.NEVER, true, 0.5, e -> this.isEnemy(player, e));
      if (hit != null && (hit.getHitEntity() != null || hit.getHitBlock() != null)) {
         if (hit.getHitEntity() != null && hit.getHitPosition().distance(eye.toVector()) > pullReach) {
            this.msg(player, "Too far to yank (" + (int)pullReach + " blocks).", NamedTextColor.RED);
            return false;
         } else {
            world.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_THROW, 1.2F, 0.6F);
            List<BlockDisplay> rope = new ArrayList<>();
            if (hit.getHitEntity() instanceof LivingEntity target) {
               this.later(() -> this.clearVine(rope, 6), 22L);
               this.timed(1, 20, age -> {
                  if (player.isOnline() && target.isValid() && !target.isDead()) {
                     Location hand = player.getLocation().add(0.0, 1.2, 0.0);
                     Location mid = target.getLocation().add(0.0, target.getHeight() / 2.0, 0.0);
                     double reach = Math.min(1.0, (age + 1) / 3.0);
                     this.layVine(rope, hand, hand.clone().add(mid.clone().subtract(hand).toVector().multiply(reach)), 0.7F, 1);
                     Vector pull = hand.toVector().subtract(mid.toVector());
                     double dist = pull.length();
                     if (dist < 2.2) {
                        this.clearVine(rope, 4);
                        return false;
                     } else {
                        Vector velocity = pull.normalize().multiply(Math.min(1.4, 0.5 + dist * 0.05));
                        velocity.setY(velocity.getY() + 0.12);
                        target.setVelocity(velocity);
                        return true;
                     }
                  } else {
                     this.clearVine(rope, 4);
                     return false;
                  }
               });
               this.msg(player, "Vine Pull: yanked " + target.getName(), NamedTextColor.DARK_GREEN);
            } else {
               Location point = hit.getHitPosition().toLocation(world);
               this.later(() -> this.clearVine(rope, 6), 27L);
               this.timed(1, 25, age -> {
                  if (!player.isOnline()) {
                     this.clearVine(rope, 4);
                     return false;
                  } else {
                     Location chest = player.getLocation().add(0.0, 1.0, 0.0);
                     Location hand = player.getLocation().add(0.0, 1.2, 0.0);
                     double reach = Math.min(1.0, (age + 1) / 3.0);
                     this.layVine(rope, hand, hand.clone().add(point.clone().subtract(hand).toVector().multiply(reach)), 0.7F, 1);
                     Vector toPoint = point.toVector().subtract(chest.toVector());
                     double dist = toPoint.length();
                     player.setFallDistance(0.0F);
                     if (dist < 2.5) {
                        player.setVelocity(player.getVelocity().multiply(0.3));
                        this.clearVine(rope, 4);
                        return false;
                     } else {
                        player.setVelocity(toPoint.normalize().multiply(Math.min(1.5, 0.7 + dist * 0.04)));
                        return true;
                     }
                  }
               });
               this.msg(player, "Vine Pull: grappling", NamedTextColor.DARK_GREEN);
            }

            return true;
         }
      } else {
         this.msg(player, "Nothing in reach.", NamedTextColor.RED);
         return false;
      }
   }

   private boolean hasBoulders(Player player) {
      List<BlockDisplay> list = this.boulders.get(player.getUniqueId());
      return list != null && !list.isEmpty();
   }

   private void clearBoulders(UUID id) {
      List<BlockDisplay> list = this.boulders.remove(id);
      if (list != null) {
         for (BlockDisplay d : list) {
            d.remove();
         }
      }
   }

   private boolean abilityEarthquake(Player player) {
      World world = player.getWorld();
      Location base = player.getLocation();
      List<Block> candidates = new ArrayList<>();

      for (int dx = -5; dx <= 5; dx++) {
         for (int dz = -5; dz <= 5; dz++) {
            double d2 = dx * dx + dz * dz;
            if (!(d2 > 25.0) && !(d2 < 2.0)) {
               for (int dy = 2; dy >= -3; dy--) {
                  Block b = world.getBlockAt(base.getBlockX() + dx, base.getBlockY() + dy, base.getBlockZ() + dz);
                  Block above = b.getRelative(BlockFace.UP);
                  if (b.getType().isSolid()
                     && b.getType() != Material.BEDROCK
                     && above.isPassable()
                     && !above.isLiquid()
                     && !(b.getState() instanceof TileState)) {
                     candidates.add(b);
                     break;
                  }
               }
            }
         }
      }

      if (candidates.isEmpty()) {
         this.msg(player, "No ground to lift.", NamedTextColor.RED);
         return false;
      } else {
         Collections.shuffle(candidates, RANDOM);
         this.clearBoulders(player.getUniqueId());
         List<BlockDisplay> list = new ArrayList<>();
         Map<BlockDisplay, Location> sources = new HashMap<>();

         for (int i = 0; i < Math.min(this.paramInt(TheringssmppluginMod.Ability.EARTHQUAKE, "blocks", 5), candidates.size()); i++) {
            Block b = candidates.get(i);
            Location source = b.getLocation().add(0.5, 1.0, 0.5);
            BlockDisplay display = (BlockDisplay)world.spawn(
               source,
               BlockDisplay.class,
               d -> {
                  d.setBlock(b.getBlockData());
                  d.setPersistent(false);
                  d.setTeleportDuration(1);
                  d.setTransformation(
                     new Transformation(new Vector3f(-0.45F, -0.45F, -0.45F), new Quaternionf(), new Vector3f(0.9F, 0.9F, 0.9F), new Quaternionf())
                  );
               }
            );
            list.add(display);
            sources.put(display, source);
            this.emitParticle(world, Particle.BLOCK, source, 25, 0.4, 0.3, 0.4, 0.0, b.getBlockData());
         }

         this.boulders.put(player.getUniqueId(), list);
         this.throwReadyAt.put(player.getUniqueId(), System.currentTimeMillis() + 500L);
         world.playSound(base, Sound.ENTITY_GENERIC_EXPLODE, 1.2F, 0.5F);
         world.playSound(base, Sound.BLOCK_GRAVEL_BREAK, 1.5F, 0.5F);
         BlockData ground = base.clone().subtract(0.0, 1.0, 0.0).getBlock().getBlockData();
         UUID id = player.getUniqueId();
         this.timed(1, 400, age -> {
            List<BlockDisplay> current = this.boulders.get(id);
            if (player.isOnline() && current != null && !current.isEmpty()) {
               double ramp = Math.min(1.0, age / 14.0);
               Location center = player.getLocation();

               for (int i = 0; i < current.size(); i++) {
                  BlockDisplay d = current.get(i);
                  Location sourcex = sources.get(d);
                  if (d.isValid() && sourcex != null) {
                     double angle = age * 0.07 + i * Math.PI * 2.0 / current.size();
                     Location orbit = center.clone().add(Math.cos(angle) * 2.2, 2.0 + Math.sin(age * 0.1 + i) * 0.2, Math.sin(angle) * 2.2);
                     Location at = sourcex.clone().add(orbit.clone().subtract(sourcex).multiply(ramp));
                     at.setYaw(age * 6.0F);
                     d.teleport(at);
                  }
               }

               return true;
            } else {
               this.clearBoulders(id);
               return false;
            }
         });
         this.later(() -> {
            if (this.boulders.get(id) == list) {
               this.clearBoulders(id);
            }
         }, 420L);
         this.msg(player, "Earthquake! Punch to hurl the blocks", NamedTextColor.DARK_GREEN);
         return true;
      }
   }

   private void throwBoulder(Player player) {
      List<BlockDisplay> list = this.boulders.get(player.getUniqueId());
      if (list != null && !list.isEmpty()) {
         BlockDisplay display = list.remove(0);
         if (list.isEmpty()) {
            this.boulders.remove(player.getUniqueId());
         }

         if (display.isValid()) {
            World world = display.getWorld();
            Location cur = display.getLocation().clone();
            Vector dir = this.aimPoint(player, 40.0).toVector().subtract(cur.toVector());
            if (dir.lengthSquared() < 1.0) {
               dir = player.getEyeLocation().getDirection();
            }

            Vector step = dir.normalize().multiply(1.3);
            world.playSound(cur, Sound.ENTITY_SNOWBALL_THROW, 1.2F, 0.5F);
            this.later(display::remove, 60L);
            this.timed(1, 40, age -> {
               if (display.isValid() && player.isOnline()) {
                  cur.add(step);
                  if (!cur.getBlock().isPassable()) {
                     this.emitParticle(world, Particle.BLOCK, cur, 25, 0.4, 0.4, 0.4, 0.0, display.getBlock());
                     world.playSound(cur, Sound.BLOCK_STONE_BREAK, 1.2F, 0.7F);
                     display.remove();
                     return false;
                  } else {
                     Location spin = cur.clone();
                     spin.setYaw(age * 25.0F);
                     display.teleport(spin);
                     this.emitParticle(world, Particle.BLOCK, cur, 2, 0.2, 0.2, 0.2, 0.0, display.getBlock());

                     for (LivingEntity target : world.getNearbyLivingEntities(cur, 1.4)) {
                        if (this.isEnemy(player, target)) {
                           RingDamage.hint("EARTHQUAKE");
                           this.abilityDamage(player, target, 3.0);
                           target.setVelocity(step.clone().normalize().multiply(0.8).setY(0.35));
                           this.emitParticle(world, Particle.BLOCK, cur, 40, 0.5, 0.5, 0.5, 0.0, display.getBlock());
                           world.playSound(cur, Sound.ENTITY_GENERIC_EXPLODE, 0.8F, 1.4F);
                           world.playSound(cur, Sound.BLOCK_STONE_BREAK, 1.5F, 0.6F);
                           display.remove();
                           return false;
                        }
                     }

                     return true;
                  }
               } else {
                  display.remove();
                  return false;
               }
            });
            int left = this.hasBoulders(player) ? this.boulders.get(player.getUniqueId()).size() : 0;
            this.msg(player, "Hurled! " + left + " block" + (left == 1 ? "" : "s") + " left", NamedTextColor.DARK_GREEN);
         }
      }
   }

   private boolean hasFastCooking(Player player) {
      EnumSet<TheringssmppluginMod.Ring> rings = this.activeRings(player);
      return rings.contains(TheringssmppluginMod.Ring.VOLCANIC) || rings.contains(TheringssmppluginMod.Ring.TIME);
   }

   private void timeHaste(Player player) {
      if (this.activeRings(player).contains(TheringssmppluginMod.Ring.TIME)) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 60, 1, true, false, true));
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onTimeMineStart(BlockDamageEvent event) {
      this.timeHaste(event.getPlayer());
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onTimeMineBreak(BlockBreakEvent event) {
      this.timeHaste(event.getPlayer());
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onTimeHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
         if (this.activeRings(attacker).contains(TheringssmppluginMod.Ring.TIME) && !this.isFriend(attacker, victim)) {
            if (this.rollProc(attacker, "time", 0.05)) {
               PotionEffectType type = RANDOM.nextBoolean() ? PotionEffectType.MINING_FATIGUE : PotionEffectType.SLOWNESS;
               victim.addPotionEffect(new PotionEffect(type, 20 + RANDOM.nextInt(41), 0, true, true, true));
               this.dust(victim.getLocation().add(0.0, 1.0, 0.0), TheringssmppluginMod.Ring.TIME.dust, 12, 0.4);
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onRingEffectImmunity(EntityPotionEffectEvent event) {
      if (event.getEntity() instanceof Player player && event.getNewEffect() != null) {
         PotionEffectType type = event.getNewEffect().getType();
         EnumSet<TheringssmppluginMod.Ring> rings = this.activeRings(player);
         if (rings.contains(TheringssmppluginMod.Ring.TIME) && (type == PotionEffectType.MINING_FATIGUE || type == PotionEffectType.SLOWNESS)
            || rings.contains(TheringssmppluginMod.Ring.HARMONY) && (type == PotionEffectType.POISON || type == PotionEffectType.WITHER)) {
            event.setCancelled(true);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onHarmonyDot(EntityDamageEvent event) {
      DamageCause cause = event.getCause();
      if ((cause == DamageCause.POISON || cause == DamageCause.WITHER)
         && event.getEntity() instanceof Player player
         && this.activeRings(player).contains(TheringssmppluginMod.Ring.HARMONY)) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onTimeBrewerOpen(InventoryOpenEvent event) {
      if (event.getPlayer() instanceof Player player && event.getInventory().getHolder() instanceof BrewingStand stand) {
         Block var6 = stand.getBlock();
         if (this.activeRings(player).contains(TheringssmppluginMod.Ring.TIME)) {
            this.fastBrewers.put(var6, player.getUniqueId());
         } else {
            this.fastBrewers.remove(var6);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onTimeBrewerPlace(BlockPlaceEvent event) {
      if (event.getBlockPlaced().getType() == Material.BREWING_STAND && this.activeRings(event.getPlayer()).contains(TheringssmppluginMod.Ring.TIME)) {
         this.fastBrewers.put(event.getBlockPlaced(), event.getPlayer().getUniqueId());
      }
   }

   private void tickFastBrewers() {
      if (!this.fastBrewers.isEmpty()) {
         Iterator<Entry<Block, UUID>> it = this.fastBrewers.entrySet().iterator();

         while (it.hasNext()) {
            Entry<Block, UUID> entry = it.next();
            Block block = entry.getKey();
            if (block.getType() != Material.BREWING_STAND) {
               it.remove();
            } else {
               Player owner = Bukkit.getPlayer(entry.getValue());
               if (owner != null
                  && this.activeRings(owner).contains(TheringssmppluginMod.Ring.TIME)
                  && block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)
                  && block.getState() instanceof BrewingStand stand
                  && stand.getBrewingTime() > 1) {
                  stand.setBrewingTime(1);
                  stand.update();
               }
            }
         }
      }
   }

   private void resetPrisonGravity(UUID id) {
      if (this.prisonGravity.remove(id)) {
         this.prisonKnock.remove(id);
         Player p = Bukkit.getPlayer(id);
         if (p != null) {
            AttributeInstance g = p.getAttribute(Attribute.GRAVITY);
            if (g != null) {
               g.setBaseValue(g.getDefaultValue());
            }

            PotionEffect held = p.getPotionEffect(PotionEffectType.SLOWNESS);
            if (held != null && held.getAmplifier() == 9) {
               p.removePotionEffect(PotionEffectType.SLOWNESS);
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPrisonMove(PlayerMoveEvent event) {
      UUID movingId = event.getPlayer().getUniqueId();
      boolean caught = this.prisonGravity.contains(movingId) && this.prisonKnock.getOrDefault(movingId, 0L) < System.currentTimeMillis();
      if (caught && !this.prisonLocked.contains(movingId)) {
         Location f = event.getFrom();
         Location t = event.getTo();
         if (t != null && (f.getX() != t.getX() || f.getZ() != t.getZ())) {
            t.setX(f.getX());
            t.setZ(f.getZ());
            event.setTo(t);
         }
      } else if (this.prisonLocked.contains(movingId)) {
         Location from = event.getFrom();
         Location to = event.getTo();
         if (to != null && (from.getX() != to.getX() || from.getZ() != to.getZ() || !(from.getY() <= to.getY()))) {
            to.setX(from.getX());
            to.setZ(from.getZ());
            if (to.getY() > from.getY()) {
               to.setY(from.getY());
            }

            event.setTo(to);
         }
      }
   }

   private boolean abilityTimePrison(Player player) {
      World world = player.getWorld();
      Location center = player.getLocation().clone();
      double radius = this.param(TheringssmppluginMod.Ability.TIME_PRISON, "radius", 10.0);
      double spin = this.param(TheringssmppluginMod.Ability.TIME_PRISON, "spin", 1.0);
      UUID casterId = player.getUniqueId();
      if (this.prisonLocked.contains(casterId)) {
         this.msg(player, "Timeout is already active", NamedTextColor.RED);
         return false;
      } else {
         this.prisonLocked.add(casterId);
         world.playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 1.5F, 0.5F);
         world.playSound(center, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 2.0F, 0.5F);
         Map<UUID, Integer> lastHit = new HashMap<>();
         double[] angle = new double[]{0.0};
         this.timed(1, 600, age -> {
            boolean cancelled = this.prisonCancel.remove(casterId);
            if (!cancelled && player.isOnline() && !player.isDead()) {
               angle[0] += (0.05 + age * 2.5E-4) * spin;
               double theta = angle[0];
               double cx = Math.cos(theta);
               double cz = Math.sin(theta);
               if (age % 5 == 0) {
                  this.circle(center, radius, TheringssmppluginMod.Ring.TIME.dust);
               }

               Location mid = center.clone().add(0.0, 0.4, 0.0);

               for (double r = -radius; r <= radius; r += 0.5) {
                  this.dust(mid.clone().add(cx * r, 0.0, cz * r), TheringssmppluginMod.Ring.TIME.dust, 1, 0.05);
               }

               for (double r = -radius; r <= radius; r += 2.0) {
                  this.dust(mid.clone().add(cx * r, 0.5, cz * r), Color.WHITE, 1, 0.05);
               }

               if (age % 10 == 0) {
                  world.playSound(center, Sound.BLOCK_NOTE_BLOCK_HAT, 1.0F, 0.6F + age / 600.0F);
               }

               boolean reroll = age % 40 == 0;
               Set<UUID> inside = new HashSet<>();

               for (Entity entity : world.getNearbyEntities(center, radius, radius + 4.0, radius)) {
                  if (entity instanceof LivingEntity living && !entity.equals(player) && !(living instanceof ArmorStand)) {
                     double dx = entity.getLocation().getX() - center.getX();
                     double dz = entity.getLocation().getZ() - center.getZ();
                     if (!(dx * dx + dz * dz > radius * radius)) {
                        if (living instanceof Player victim && victim.getGameMode() != GameMode.SPECTATOR && this.isEnemy(player, victim)) {
                           inside.add(victim.getUniqueId());
                           if (reroll || !this.prisonGravity.contains(victim.getUniqueId())) {
                              AttributeInstance g = victim.getAttribute(Attribute.GRAVITY);
                              if (g != null) {
                                 g.setBaseValue(-0.02 + RANDOM.nextDouble() * 0.2);
                                 this.prisonGravity.add(victim.getUniqueId());
                              }
                           }
                        }

                        if (this.isEnemy(player, living)) {
                           living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 6, 9, true, false, false));
                           double along = Math.abs(dx * cz - dz * cx);
                           double height = entity.getLocation().getY() - center.getY();
                           if (along < 0.9 && height < 0.8 && height > -2.5 && age - lastHit.getOrDefault(entity.getUniqueId(), -100) >= 10) {
                              lastHit.put(entity.getUniqueId(), age);
                              Vector push = new Vector(-cz, 0.0, cx);
                              if (push.dot(new Vector(dx, 0.0, dz)) < 0.0) {
                                 push.multiply(-1);
                              }

                              this.prisonKnock.put(entity.getUniqueId(), System.currentTimeMillis() + 600L);
                              living.setVelocity(push.multiply(1.1).setY(0.45));
                              RingDamage.hint("TIME_PRISON");
                              this.abilityDamage(player, living, 2.0);
                              world.playSound(living.getLocation(), Sound.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.8F);
                           }
                        }
                     }
                  }
               }

               for (UUID u : new ArrayList<>(this.prisonGravity)) {
                  if (!inside.contains(u)) {
                     this.resetPrisonGravity(u);
                  }
               }

               if (age < 598) {
                  return true;
               } else {
                  this.prisonLocked.remove(casterId);

                  for (UUID ux : new ArrayList<>(this.prisonGravity)) {
                     this.resetPrisonGravity(ux);
                  }

                  return false;
               }
            } else {
               this.prisonLocked.remove(casterId);

               for (UUID ux : new ArrayList<>(this.prisonGravity)) {
                  this.resetPrisonGravity(ux);
               }

               if (cancelled && player.isOnline()) {
                  this.msg(player, "Timeout cancelled", NamedTextColor.GRAY);
               }

               return false;
            }
         });
         this.msg(player, "Timeout! You can't move for 30s", NamedTextColor.LIGHT_PURPLE);
         return true;
      }
   }

   private ItemStack[] cloneItems(ItemStack[] items) {
      ItemStack[] out = new ItemStack[items.length];

      for (int i = 0; i < items.length; i++) {
         out[i] = items[i] == null ? null : items[i].clone();
      }

      return out;
   }

   private List<ItemStack> itemsOf(ItemStack[]... arrays) {
      List<ItemStack> list = new ArrayList<>();

      for (ItemStack[] array : arrays) {
         for (ItemStack item : array) {
            if (item != null && !item.getType().isAir()) {
               list.add(item);
            }
         }
      }

      return list;
   }

   private boolean abilityTimeStasis(Player player) {
      player.addPotionEffect(
         new PotionEffect(
            PotionEffectType.SPEED,
            (int)(this.param(TheringssmppluginMod.Ability.TIME_STASIS, "seconds", 30.0) * 20.0 * this.durMult(TheringssmppluginMod.Ability.TIME_STASIS)),
            this.paramInt(TheringssmppluginMod.Ability.TIME_STASIS, "speed", 3) - 1,
            false,
            true,
            true
         )
      );
      player.addPotionEffect(
         new PotionEffect(
            PotionEffectType.HASTE,
            (int)(this.param(TheringssmppluginMod.Ability.TIME_STASIS, "seconds", 30.0) * 20.0 * this.durMult(TheringssmppluginMod.Ability.TIME_STASIS)),
            this.paramInt(TheringssmppluginMod.Ability.TIME_STASIS, "haste", 2) - 1,
            false,
            true,
            true
         )
      );
      player.getWorld().playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, 1.5F, 1.2F);
      this.emitParticle(player.getWorld(), Particle.REVERSE_PORTAL, player.getLocation().add(0.0, 1.0, 0.0), 40, 0.4, 0.8, 0.4, 0.1);
      this.msg(player, "Time Warp! Speed III and Haste II for 30s", NamedTextColor.LIGHT_PURPLE);
      return true;
   }

   private void rewind(Player player, TheringssmppluginMod.Stasis saved) {
      UUID id = player.getUniqueId();
      if (this.stasis.get(id) == saved) {
         this.stasis.remove(id);
         if (player.isOnline() && !player.isDead()) {
            PlayerInventory inv = player.getInventory();
            ItemStack[] nowStorage = this.cloneItems(inv.getStorageContents());
            ItemStack[] nowArmor = this.cloneItems(inv.getArmorContents());
            ItemStack[] nowOff = new ItemStack[]{inv.getItemInOffHand().clone()};
            Map<Material, Integer> surplus = new EnumMap<>(Material.class);

            for (ItemStack item : this.itemsOf(nowStorage, nowArmor, nowOff)) {
               surplus.merge(item.getType(), item.getAmount(), Integer::sum);
            }

            for (ItemStack item : this.itemsOf(saved.storage(), saved.armor(), new ItemStack[]{saved.offhand()})) {
               surplus.merge(item.getType(), -item.getAmount(), Integer::sum);
            }

            List<ItemStack> extras = new ArrayList<>();

            for (ItemStack item : this.itemsOf(nowStorage, nowArmor, nowOff)) {
               int left = surplus.getOrDefault(item.getType(), 0);
               if (left > 0 && !this.isEly(item)) {
                  int take = Math.min(left, item.getAmount());
                  ItemStack part = item.clone();
                  part.setAmount(take);
                  extras.add(part);
                  surplus.put(item.getType(), left - take);
               }
            }

            inv.setStorageContents(this.cloneItems(saved.storage()));
            inv.setArmorContents(this.cloneItems(saved.armor()));
            inv.setItemInOffHand(saved.offhand().clone());

            for (ItemStack extra : extras) {
               for (ItemStack leftover : inv.addItem(new ItemStack[]{extra}).values()) {
                  player.getWorld().dropItemNaturally(player.getLocation(), leftover);
               }
            }

            Location from = player.getLocation();
            this.emitParticle(from.getWorld(), Particle.REVERSE_PORTAL, from.clone().add(0.0, 1.0, 0.0), 40, 0.4, 0.8, 0.4, 0.1);
            Location back = saved.loc().clone();
            back.setYaw(from.getYaw());
            back.setPitch(from.getPitch());
            player.teleport(back);
            player.setFallDistance(0.0F);
            player.setVelocity(new Vector(0, 0, 0));
            this.emitParticle(back.getWorld(), Particle.REVERSE_PORTAL, back.clone().add(0.0, 1.0, 0.0), 40, 0.4, 0.8, 0.4, 0.1);
            back.getWorld().playSound(back, Sound.ENTITY_ENDERMAN_TELEPORT, 1.2F, 0.6F);
            this.msg(player, "Time rewinds...", NamedTextColor.LIGHT_PURPLE);
         }
      }
   }

   private boolean inStasis(Player player) {
      return this.stasis.containsKey(player.getUniqueId());
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onStasisDrop(PlayerDropItemEvent event) {
      if (this.inStasis(event.getPlayer())) {
         event.setCancelled(true);
         this.msg(event.getPlayer(), "You can't do that during Time Stasis", NamedTextColor.RED);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onStasisOpen(InventoryOpenEvent event) {
      if (event.getPlayer() instanceof Player player && this.inStasis(player)) {
         InventoryType type = event.getInventory().getType();
         if (type != InventoryType.CRAFTING && type != InventoryType.PLAYER && type != InventoryType.CREATIVE) {
            event.setCancelled(true);
            this.msg(player, "You can't do that during Time Stasis", NamedTextColor.RED);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onStasisPlace(BlockPlaceEvent event) {
      if (this.inStasis(event.getPlayer())) {
         event.setCancelled(true);
         this.msg(event.getPlayer(), "You can't do that during Time Stasis", NamedTextColor.RED);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onStasisCraft(CraftItemEvent event) {
      if (event.getWhoClicked() instanceof Player player && this.inStasis(player)) {
         event.setCancelled(true);
         this.msg(player, "You can't do that during Time Stasis", NamedTextColor.RED);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onStasisFrame(PlayerInteractEntityEvent event) {
      if (this.inStasis(event.getPlayer()) && (event.getRightClicked() instanceof ItemFrame || event.getRightClicked() instanceof ArmorStand)) {
         event.setCancelled(true);
         this.msg(event.getPlayer(), "You can't do that during Time Stasis", NamedTextColor.RED);
      }
   }

   private boolean abilityTheWorld(Player player) {
      if (this.timeStop != null) {
         this.msg(player, "Time is already stopped!", NamedTextColor.RED);
         return false;
      } else {
         World world = player.getWorld();
         Location center = player.getLocation().clone();
         int ticks = (int)Math.round(this.param(TheringssmppluginMod.Ability.THE_WORLD, "seconds", 6.0) * 20.0);
         double radius = this.param(TheringssmppluginMod.Ability.THE_WORLD, "chunks", 9.0) * 16.0;
         Color purple = Color.fromRGB(200, 160, 255);
         TheringssmppluginMod.TimeStopState ts = new TheringssmppluginMod.TimeStopState(player.getUniqueId());
         this.timeStop = ts;

         for (Entity entity : world.getNearbyEntities(center, radius, 320.0, radius)) {
            if (!entity.equals(player) && !(Math.hypot(entity.getLocation().getX() - center.getX(), entity.getLocation().getZ() - center.getZ()) > radius)) {
               if (entity instanceof LivingEntity living) {
                  if (!(living instanceof ArmorStand) && !living.isDead() && !(living instanceof Player other && other.getGameMode() == GameMode.SPECTATOR)) {
                     this.freeze(living, ticks, living instanceof Player ? purple : null, false);
                     ts.frozenIds.add(living.getUniqueId());
                     if (living instanceof Player otherx) {
                        otherx.sendActionBar(Component.text("TIME HAS STOPPED", NamedTextColor.LIGHT_PURPLE));
                        otherx.playSound(otherx.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 2.0F, 0.5F);
                     }
                  }
               } else if ((entity instanceof Projectile || entity instanceof Item || entity instanceof FallingBlock || entity instanceof TNTPrimed)
                  && !(entity instanceof Projectile projectile && player.equals(projectile.getShooter()))) {
                  ts.paused
                     .add(
                        new TheringssmppluginMod.Paused(
                           entity, entity.getVelocity(), entity.hasGravity(), entity instanceof TNTPrimed tnt ? tnt.getFuseTicks() : -1
                        )
                     );
                  entity.setGravity(false);
                  entity.setVelocity(new Vector(0, 0, 0));
               }
            }
         }

         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, ticks, 2, true, true, true));
         player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, ticks, 1, true, true, true));
         world.playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 3.0F, 0.5F);
         world.playSound(center, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 2.0F, 0.6F);
         this.msg(player, "THE WORLD! Time has stopped", NamedTextColor.LIGHT_PURPLE);
         this.timed(1, 30, age -> {
            this.circle(center, 2.0 + age * 1.4, purple);
            return true;
         });
         this.timed(1, ticks + 2, age -> {
            if (this.timeStop != ts) {
               return false;
            } else if (player.isOnline() && !player.isDead()) {
               for (TheringssmppluginMod.Paused p : ts.paused) {
                  if (p.entity().isValid()) {
                     p.entity().setVelocity(new Vector(0, 0, 0));
                     if (p.fuse() >= 0 && p.entity() instanceof TNTPrimed tntx) {
                        tntx.setFuseTicks(p.fuse());
                     }
                  }
               }

               if (age % 4 == 0) {
                  this.circle(player.getLocation(), 1.2, purple);
               }

               return true;
            } else {
               this.endTimeStop();
               return false;
            }
         });
         this.later(() -> {
            if (this.timeStop == ts) {
               this.endTimeStop();
            }
         }, ticks + 1L);
         return true;
      }
   }

   private void endTimeStop() {
      TheringssmppluginMod.TimeStopState ts = this.timeStop;
      if (ts != null) {
         this.timeStop = null;

         for (TheringssmppluginMod.Paused p : ts.paused) {
            if (p.entity().isValid()) {
               p.entity().setGravity(p.gravity());
               p.entity().setVelocity(p.velocity());
            }
         }

         for (UUID id : ts.frozenIds) {
            this.releaseFrozen(id);
         }

         Player caster = Bukkit.getPlayer(ts.caster);

         for (Entry<UUID, Double> entry : ts.pending.entrySet()) {
            if (Bukkit.getEntity(entry.getKey()) instanceof LivingEntity living && living.isValid() && !living.isDead()) {
               double amount = Math.min(entry.getValue(), living.getHealth() + living.getAbsorptionAmount() - 1.0);
               if (!(amount <= 0.0)) {
                  this.emitParticle(living.getWorld(), Particle.CRIT, living.getLocation().add(0.0, 1.0, 0.0), 25, 0.4, 0.6, 0.4, 0.3);
                  if (caster != null) {
                     RingDamage.hint("THE_WORLD");
                     this.abilityDamage(caster, living, amount);
                  } else {
                     living.damage(amount);
                  }
               }
            }
         }

         if (caster != null) {
            caster.getWorld().playSound(caster.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 3.0F, 1.2F);
            this.msg(caster, "Time resumes", NamedTextColor.LIGHT_PURPLE);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onTimeStopDamage(EntityDamageEvent event) {
      TheringssmppluginMod.TimeStopState ts = this.timeStop;
      if (ts != null) {
         Entity victim = event.getEntity();
         if (event instanceof EntityDamageByEntityEvent byEntity) {
            Entity damager = byEntity.getDamager();
            if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter) {
               damager = shooter;
            }

            if (ts.frozenIds.contains(damager.getUniqueId())) {
               event.setCancelled(true);
               return;
            }

            if (ts.frozenIds.contains(victim.getUniqueId())) {
               Player caster = Bukkit.getPlayer(ts.caster);
               if (damager.getUniqueId().equals(ts.caster) && caster != null && this.isEnemy(caster, victim)) {
                  ts.pending.merge(victim.getUniqueId(), event.getDamage(), Double::sum);
                  this.emitParticle(victim.getWorld(), Particle.CRIT, victim.getLocation().add(0.0, 1.0, 0.0), 8, 0.3, 0.5, 0.3, 0.1);
                  victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 0.6F);
               }

               event.setCancelled(true);
               return;
            }
         }

         if (ts.frozenIds.contains(victim.getUniqueId())) {
            DamageCause cause = event.getCause();
            if (cause != DamageCause.VOID && cause != DamageCause.KILL && cause != DamageCause.SUICIDE) {
               event.setCancelled(true);
            }
         }
      }
   }

   private boolean timeStopped(Player player) {
      return this.timeStop != null && this.timeStop.frozenIds.contains(player.getUniqueId());
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onTimeStopInteract(PlayerInteractEvent event) {
      if (this.timeStopped(event.getPlayer())) {
         ItemStack held = event.getItem();
         if (held == null || !held.getType().isEdible() || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
         } else {
            event.setUseInteractedBlock(Result.DENY);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onTimeStopBreak(BlockBreakEvent event) {
      if (this.timeStopped(event.getPlayer())) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onTimeStopPlace(BlockPlaceEvent event) {
      if (this.timeStopped(event.getPlayer())) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onHarmonyEat(PlayerItemConsumeEvent event) {
      Player player = event.getPlayer();
      if (this.activeRings(player).contains(TheringssmppluginMod.Ring.HARMONY) && event.getItem().getType().isEdible()) {
         float before = player.getSaturation();
         boolean gap = event.getItem().getType() == Material.GOLDEN_APPLE;
         this.later(() -> {
            if (player.isOnline()) {
               float gain = player.getSaturation() - before;
               if (gain > 0.0F) {
                  player.setSaturation(Math.min((float)player.getFoodLevel(), before + gain * 1.5F));
               }

               if (gap) {
                  player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 1200, 0, false, true, true));
               }
            }
         }, 1L);
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onHarmonyCombo(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
         if (this.activeRings(attacker).contains(TheringssmppluginMod.Ring.HARMONY) && !this.isFriend(attacker, victim)) {
            UUID id = attacker.getUniqueId();
            long now = System.currentTimeMillis();
            int combo = now - this.harmonyComboAt.getOrDefault(id, 0L) <= 2000L ? this.harmonyCombo.getOrDefault(id, 0) + 1 : 1;
            this.harmonyCombo.put(id, combo);
            this.harmonyComboAt.put(id, now);
            if (combo >= 3 && event.getFinalDamage() > 0.0) {
               this.heal(attacker, event.getFinalDamage() * 0.5);
               this.emitParticle(attacker.getWorld(), Particle.HEART, attacker.getLocation().add(0.0, 2.0, 0.0), 2, 0.3, 0.2, 0.3, 0.0);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onHarmonySmite(EntityDamageByEntityEvent event) {
      Entity damager = event.getDamager();
      if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter) {
         damager = shooter;
      }

      if (damager instanceof Player attacker
         && UNDEAD.contains(event.getEntity().getType())
         && this.activeRings(attacker).contains(TheringssmppluginMod.Ring.HARMONY)) {
         event.setDamage(event.getDamage() * 2.0);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onHarmonyPlant(BlockPlaceEvent event) {
      Block block = event.getBlockPlaced();
      if (CROP_BLOCKS.contains(block.getType()) && this.activeRings(event.getPlayer()).contains(TheringssmppluginMod.Ring.HARMONY)) {
         this.later(() -> {
            if (CROP_BLOCKS.contains(block.getType()) && block.getBlockData() instanceof Ageable crop) {
               crop.setAge(crop.getMaximumAge());
               block.setBlockData(crop);
               this.emitParticle(block.getWorld(), Particle.HAPPY_VILLAGER, block.getLocation().add(0.5, 0.5, 0.5), 8, 0.3, 0.3, 0.3, 0.0);
            }
         }, 1L);
      }
   }

   private void restoreDrained(List<TheringssmppluginMod.DrainedBlock> drained) {
      for (TheringssmppluginMod.DrainedBlock d : drained) {
         if (d.block().getType() == d.expected()) {
            d.block().setBlockData(d.original(), false);
         }
      }
   }

   private boolean abilityNaturesTouch(Player player) {
      World world = player.getWorld();
      Location center = player.getLocation();
      int radius = this.paramInt(TheringssmppluginMod.Ability.NATURES_TOUCH, "radius", 5);
      List<TheringssmppluginMod.DrainedBlock> drained = new ArrayList<>();
      List<Block> surfaces = new ArrayList<>();
      Set<Block> dead = new HashSet<>();

      for (int dx = -radius; dx <= radius; dx++) {
         for (int dz = -radius; dz <= radius; dz++) {
            if (dx * dx + dz * dz <= radius * radius) {
               for (int dy = 2; dy >= -2; dy--) {
                  Block ground = world.getBlockAt(center.getBlockX() + dx, center.getBlockY() + dy, center.getBlockZ() + dz);
                  Material type = ground.getType();
                  if (type == Material.GRASS_BLOCK || type == Material.MOSS_BLOCK || type == Material.PODZOL || type == Material.MYCELIUM) {
                     Block above = ground.getRelative(BlockFace.UP);
                     Material plant = above.getType();
                     if (plant == Material.SHORT_GRASS || plant == Material.FERN || Tag.SMALL_FLOWERS.isTagged(plant)) {
                        drained.add(new TheringssmppluginMod.DrainedBlock(above, above.getBlockData(), Material.AIR));
                        above.setType(Material.AIR, false);
                     } else if (plant == Material.TALL_GRASS || plant == Material.LARGE_FERN) {
                        Block top = above.getRelative(BlockFace.UP);
                        drained.add(new TheringssmppluginMod.DrainedBlock(above, above.getBlockData(), Material.AIR));
                        if (top.getType() == plant) {
                           drained.add(new TheringssmppluginMod.DrainedBlock(top, top.getBlockData(), Material.AIR));
                           top.setType(Material.AIR, false);
                        }

                        above.setType(Material.AIR, false);
                     }

                     drained.add(new TheringssmppluginMod.DrainedBlock(ground, ground.getBlockData(), Material.COARSE_DIRT));
                     ground.setType(Material.COARSE_DIRT, false);
                     surfaces.add(ground);
                     dead.add(ground);
                     break;
                  }
               }
            }
         }
      }

      if (surfaces.isEmpty()) {
         this.harmonySupport(player);
         world.playSound(center, Sound.BLOCK_NOTE_BLOCK_CHIME, 1.5F, 1.2F);
         this.msg(player, "Nature's Touch! (no living land nearby)", NamedTextColor.GREEN);
         return true;
      } else {
         this.heal(player, Math.min(this.param(TheringssmppluginMod.Ability.NATURES_TOUCH, "healHearts", 4.0) * 2.0, surfaces.size() * 0.5));
         this.harmonySupport(player);
         this.emitParticle(world, Particle.HEART, player.getLocation().add(0.0, 2.0, 0.0), 6, 0.4, 0.3, 0.4, 0.0);
         world.playSound(center, Sound.BLOCK_MOSS_BREAK, 2.0F, 0.6F);
         world.playSound(center, Sound.ITEM_BONE_MEAL_USE, 1.5F, 0.6F);
         this.timed(1, 16, age -> {
            Location to = player.getLocation().add(0.0, 1.0, 0.0);
            double t = (age + 1) / 16.0;

            for (int i = 0; i < surfaces.size(); i += 3) {
               Location from = surfaces.get(i).getLocation().add(0.5, 1.0, 0.5);
               this.dust(from.clone().add(to.clone().subtract(from).toVector().multiply(t)), TheringssmppluginMod.Ring.HARMONY.dust, 1, 0.05);
            }

            return true;
         });
         this.drainedPending.add(drained);
         this.timed(
            10,
            600,
            age -> {
               if (this.drainedPending.stream().noneMatch(l -> l == drained)) {
                  return false;
               } else {
                  for (LivingEntity entity : world.getNearbyLivingEntities(center, radius + 1, 4.0, radius + 1)) {
                     if (!entity.equals(player)
                        && !(entity instanceof ArmorStand)
                        && dead.contains(entity.getLocation().clone().subtract(0.0, 0.3, 0.0).getBlock())) {
                        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 1, true, false, true));
                     }
                  }

                  return true;
               }
            }
         );
         this.later(() -> {
            if (this.drainedPending.removeIf(l -> l == drained)) {
               this.restoreDrained(drained);
               world.playSound(center, Sound.ITEM_BONE_MEAL_USE, 1.5F, 1.2F);
            }
         }, 600L);
         this.msg(player, "Nature's Touch!", NamedTextColor.GREEN);
         return true;
      }
   }

   private boolean mendArmor(Player player, int amount) {
      ItemStack[] armor = player.getInventory().getArmorContents();
      boolean any = false;

      for (ItemStack piece : armor) {
         if (piece != null && !piece.getType().isAir() && piece.getItemMeta() instanceof Damageable meta && meta.hasDamage()) {
            meta.setDamage(Math.max(0, meta.getDamage() - amount));
            piece.setItemMeta(meta);
            any = true;
         }
      }

      if (any) {
         player.getInventory().setArmorContents(armor);
      }

      return any;
   }

   private void harmonySupport(Player player) {
      World world = player.getWorld();
      Location center = player.getLocation();
      List<Player> team = new ArrayList<>();
      team.add(player);

      for (Player other : world.getNearbyPlayers(center, this.param(TheringssmppluginMod.Ability.NATURES_TOUCH, "allyRadius", 10.0))) {
         if (!other.equals(player) && other.getGameMode() != GameMode.SPECTATOR && !other.isDead() && this.isTrusted(player, other)) {
            team.add(other);
         }
      }

      float[] pitches = new float[]{0.84F, 1.0F, 1.26F};

      for (int i = 0; i < pitches.length; i++) {
         float pitch = pitches[i];
         this.later(() -> world.playSound(center, Sound.BLOCK_NOTE_BLOCK_CHIME, 2.0F, pitch), i * 4L);
      }

      this.timed(1, 10, age -> {
         double r = this.param(TheringssmppluginMod.Ability.NATURES_TOUCH, "allyRadius", 10.0) * (age + 1) / 10.0;

         for (int k = 0; k < 24; k++) {
            double a = k * Math.PI * 2.0 / 24.0;
            this.emitParticle(world, Particle.NOTE, center.clone().add(Math.cos(a) * r, 1.0, Math.sin(a) * r), 0, RANDOM.nextInt(25) / 24.0, 0.0, 0.0, 1.0);
         }

         return true;
      });

      for (Player member : team) {
         member.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 200, 1, false, true, true));
         member.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160, 0, false, true, true));
         if (!member.equals(player)) {
            this.heal(member, 4.0);
         }

         this.emitParticle(world, Particle.HEART, member.getLocation().add(0.0, 2.0, 0.0), 4, 0.4, 0.3, 0.4, 0.0);
         if (this.mendArmor(member, 16)) {
            this.emitParticle(world, Particle.ENCHANT, member.getLocation().add(0.0, 1.0, 0.0), 30, 0.5, 0.8, 0.5, 0.5);
            member.sendActionBar(Component.text("Your armor was mended", NamedTextColor.GREEN));
         }
      }
   }

   private double wiltHealth() {
      return this.param(TheringssmppluginMod.Ability.WILT, "hearts", 2.0) * 2.0;
   }

   private void applyWiltLock(Player owner, LivingEntity target) {
      UUID id = target.getUniqueId();
      if (owner.getUniqueId().equals(this.wiltMarks.get(id)) && !this.wiltLocked.contains(id)) {
         Long until = this.wiltedUntil.get(id);
         if (until != null && until >= System.currentTimeMillis()) {
            AttributeInstance max = target.getAttribute(Attribute.MAX_HEALTH);
            if (max != null) {
               double cut = Math.min(this.wiltHealth(), Math.max(0.0, max.getValue() - 2.0));
               max.addTransientModifier(new AttributeModifier(this.wiltKey(), -cut, Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
               if (target.getHealth() > max.getValue()) {
                  target.setHealth(max.getValue());
               }

               this.wiltLocked.add(id);
               this.emitParticle(target.getWorld(), Particle.SMOKE, target.getLocation().add(0.0, 1.0, 0.0), 20, 0.4, 0.7, 0.4, 0.02);
               if (target instanceof Player victimPlayer) {
                  victimPlayer.sendActionBar(Component.text("Your max health is locked: -2 hearts", NamedTextColor.DARK_GREEN));
               }
            }
         }
      }
   }

   private NamespacedKey wiltKey() {
      return new NamespacedKey(this, "harmony_wilt");
   }

   private void clearWilt(LivingEntity target) {
      AttributeInstance max = target.getAttribute(Attribute.MAX_HEALTH);
      if (max != null) {
         for (AttributeModifier modifier : (Iterable<AttributeModifier>)(Iterable<?>)(new ArrayList(max.getModifiers()))) {
            if (this.wiltKey().equals(modifier.getKey())) {
               max.removeModifier(modifier);
            }
         }
      }

      this.wiltedUntil.remove(target.getUniqueId());
      this.wiltMarks.remove(target.getUniqueId());
      this.wiltLocked.remove(target.getUniqueId());
   }

   private boolean abilityWilt(Player player) {
      LivingEntity target = this.targetInSight(player, 30.0);
      if (target == null) {
         List<LivingEntity> near = this.targetsAround(player, this.aimPoint(player, 30.0), 4.0, 1);
         if (!near.isEmpty()) {
            target = near.get(0);
         }
      }

      if (target == null) {
         this.msg(player, "No enemy there.", NamedTextColor.RED);
         return false;
      } else {
         LivingEntity victim = target;
         this.clearWilt(victim);
         double before = victim.getHealth();
         double var10003 = this.wiltHealth();
         RingDamage.hint("WILT");
         this.abilityDamage(player, victim, var10003);
         double stolen = Math.max(0.0, before - Math.max(0.0, victim.getHealth()));
         AttributeInstance own = player.getAttribute(Attribute.MAX_HEALTH);
         if (own != null) {
            player.setHealth(Math.min(own.getValue(), player.getHealth() + Math.min(stolen, this.wiltHealth())));
         }

         long until = System.currentTimeMillis() + 20000L;
         this.wiltedUntil.put(victim.getUniqueId(), until);
         this.wiltMarks.put(victim.getUniqueId(), player.getUniqueId());
         Location at = victim.getLocation().add(0.0, 1.0, 0.0);
         this.emitParticle(victim.getWorld(), Particle.SMOKE, at, 30, 0.4, 0.7, 0.4, 0.02);
         this.dust(at, TheringssmppluginMod.Ring.HARMONY.dust, 20, 0.5);
         victim.getWorld().playSound(at, Sound.BLOCK_MOSS_BREAK, 1.5F, 0.5F);
         victim.getWorld().playSound(at, Sound.ENTITY_WITHER_AMBIENT, 0.6F, 1.6F);
         if (victim instanceof Player victimPlayer) {
            victimPlayer.sendActionBar(Component.text("Your life is stolen: -2 hearts", NamedTextColor.DARK_GREEN));
         }

         this.later(() -> {
            Long current = this.wiltedUntil.get(victim.getUniqueId());
            if (current != null && current == until) {
               this.clearWilt(victim);
               if (victim instanceof Player back && back.isOnline()) {
                  back.sendActionBar(Component.text("Your life returns", NamedTextColor.GREEN));
               }
            }
         }, 401L);
         this.msg(player, "Wilt! You stole 2 hearts from " + victim.getName(), NamedTextColor.GREEN);
         return true;
      }
   }

   private boolean abilityRingOfLife(Player player) {
      World world = player.getWorld();
      Location center = player.getLocation().clone();
      UUID casterId = player.getUniqueId();
      long lifeTicks = Math.round(this.param(TheringssmppluginMod.Ability.RING_OF_LIFE, "seconds", 25.0) * 20.0);
      double lifeRadius = this.param(TheringssmppluginMod.Ability.RING_OF_LIFE, "radius", 10.0);
      long until = System.currentTimeMillis() + lifeTicks * 50L;
      List<Player> members = new ArrayList<>();
      members.add(player);

      for (Player other : world.getNearbyPlayers(center, lifeRadius)) {
         if (!other.equals(player) && other.getGameMode() != GameMode.SPECTATOR && !other.isDead() && this.isTrusted(player, other)) {
            members.add(other);
         }
      }

      this.lifeRings.put(casterId, until);

      for (Player member : members) {
         member.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, (int)lifeTicks, 2, false, true, true));
         if (!member.equals(player)) {
            this.lifeBound.put(member.getUniqueId(), casterId);
            member.sendActionBar(Component.text("Ring of Life protects you for " + num(lifeTicks / 20.0) + "s", NamedTextColor.GREEN));
         }
      }

      world.playSound(center, Sound.BLOCK_BEACON_POWER_SELECT, 2.0F, 1.2F);
      world.playSound(center, Sound.ITEM_TOTEM_USE, 1.0F, 1.5F);
      this.timed(1, 20, age -> {
         this.circle(center, lifeRadius * (age + 1) / 20.0, TheringssmppluginMod.Ring.HARMONY.dust);
         return true;
      });
      this.timed(20, (int)lifeTicks, age -> {
         Long end = this.lifeRings.get(casterId);
         if (end != null && end == until && player.isOnline()) {
            this.dust(player.getLocation().add(0.0, 2.3, 0.0), TheringssmppluginMod.Ring.HARMONY.dust, 6, 0.3);

            for (Entry<UUID, UUID> e : this.lifeBound.entrySet()) {
               Player protectedPlayer = e.getValue().equals(casterId) ? Bukkit.getPlayer(e.getKey()) : null;
               if (protectedPlayer != null) {
                  this.emitParticle(world, Particle.HEART, protectedPlayer.getLocation().add(0.0, 2.3, 0.0), 1, 0.2, 0.1, 0.2, 0.0);
               }
            }

            return true;
         } else {
            return false;
         }
      });
      this.later(() -> {
         Long end = this.lifeRings.get(casterId);
         if (end != null && end == until) {
            this.lifeRings.remove(casterId);
            this.lifeBound.values().removeIf(c -> c.equals(casterId));
         }
      }, lifeTicks + 2L);
      this.msg(player, "Ring of Life! " + (members.size() - 1) + " teammate" + (members.size() == 2 ? "" : "s") + " protected", NamedTextColor.GREEN);
      return true;
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingOfLifeSave(EntityDamageEvent event) {
      if (event.getEntity() instanceof Player player) {
         UUID casterId = this.lifeBound.get(player.getUniqueId());
         if (casterId != null) {
            Long until = this.lifeRings.get(casterId);
            if (until != null && until > System.currentTimeMillis()) {
               DamageCause cause = event.getCause();
               if (cause != DamageCause.VOID && cause != DamageCause.KILL && cause != DamageCause.SUICIDE) {
                  if (!(event.getFinalDamage() < player.getHealth() + player.getAbsorptionAmount())) {
                     event.setCancelled(true);
                     this.lifeBound.remove(player.getUniqueId());
                     AttributeInstance max = player.getAttribute(Attribute.MAX_HEALTH);
                     player.setHealth(Math.min(max != null ? max.getValue() : 20.0, 10.0));

                     for (PotionEffectType type : NEGATIVE_EFFECTS) {
                        player.removePotionEffect(type);
                     }

                     player.setFireTicks(0);
                     player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 4, true, true, true));
                     this.emitParticle(player.getWorld(), Particle.TOTEM_OF_UNDYING, player.getLocation().add(0.0, 1.0, 0.0), 60, 0.4, 0.8, 0.4, 0.4);
                     player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 1.0F, 1.0F);
                     player.sendActionBar(Component.text("The Ring of Life revived you!", NamedTextColor.GREEN));
                     Player caster = Bukkit.getPlayer(casterId);
                     if (caster != null) {
                        caster.sendActionBar(Component.text(player.getName() + " was revived by your Ring of Life", NamedTextColor.GREEN));
                     }
                  }
               }
            } else {
               this.lifeBound.remove(player.getUniqueId());
            }
         }
      }
   }

   private void cleanupTimeHarmony(Player player) {
      UUID id = player.getUniqueId();
      this.stasis.remove(id);
      this.harmonyCombo.remove(id);
      this.harmonyComboAt.remove(id);
      this.lifeBound.remove(id);
      if (this.lifeRings.remove(id) != null) {
         for (Entry<UUID, UUID> e : new ArrayList<>(this.lifeBound.entrySet())) {
            if (e.getValue().equals(id)) {
               this.lifeBound.remove(e.getKey());
               Player member = Bukkit.getPlayer(e.getKey());
               if (member != null) {
                  member.removePotionEffect(PotionEffectType.REGENERATION);
               }
            }
         }
      }

      if (this.timeStop != null && this.timeStop.caster.equals(id)) {
         this.endTimeStop();
      }
   }

   @EventHandler
   public void onTimeHarmonyDeath(PlayerDeathEvent event) {
      this.cleanupTimeHarmony(event.getPlayer());
      this.clearWilt(event.getPlayer());
   }

   @EventHandler
   public void onTideThrow(ProjectileLaunchEvent event) {
      if (event.getEntity() instanceof Trident trident
         && trident.getShooter() instanceof Player player
         && this.activeRings(player).contains(TheringssmppluginMod.Ring.TIDE)) {
         trident.setVelocity(trident.getVelocity().multiply(1.5));
      }
   }

   private boolean ignoresRingOwner(EntityType type, EnumSet<TheringssmppluginMod.Ring> rings) {
      if (!rings.contains(TheringssmppluginMod.Ring.TIDE) || type != EntityType.DROWNED && type != EntityType.GUARDIAN && type != EntityType.ELDER_GUARDIAN) {
         return rings.contains(TheringssmppluginMod.Ring.HEX) && UNDEAD.contains(type)
            ? true
            : rings.contains(TheringssmppluginMod.Ring.VOLCANIC) && (type == EntityType.PIGLIN || type == EntityType.PIGLIN_BRUTE || type == EntityType.HOGLIN);
      } else {
         return true;
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onRingMobTarget(EntityTargetLivingEntityEvent event) {
      if (event.getTarget() instanceof Player player && this.ignoresRingOwner(event.getEntity().getType(), this.activeRings(player))) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onRingMobHit(EntityDamageByEntityEvent event) {
      if (event.getEntity() instanceof Player player) {
         Entity attacker = event.getDamager();
         if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter) {
            attacker = shooter;
         }

         if (this.ignoresRingOwner(attacker.getType(), this.activeRings(player))) {
            event.setCancelled(true);
         }
      }
   }

   LivingEntity targetInSight(Player player, double range) {
      Location eye = player.getEyeLocation();
      World world = player.getWorld();
      RayTraceResult hit = world.rayTraceEntities(eye, eye.getDirection(), range, 1.0, e -> e instanceof LivingEntity && this.isEnemy(player, e));
      if (hit != null && hit.getHitEntity() instanceof LivingEntity target) {
         Location var10 = target.getLocation().add(0.0, target.getHeight() / 2.0, 0.0);
         RayTraceResult wall = world.rayTraceBlocks(
            eye, var10.toVector().subtract(eye.toVector()).normalize(), eye.distance(var10), FluidCollisionMode.NEVER, true
         );
         return wall == null ? target : null;
      } else {
         return null;
      }
   }

   private void delayedAbilityDamage(Player owner, LivingEntity target, double amount) {
      TheringssmppluginMod.Ability ctx = this.currentAbility;
      Bukkit.getScheduler().runTask(this, () -> {
         if (target.isValid() && !target.isDead()) {
            target.setNoDamageTicks(0);
            this.abilityDamage(owner, target, amount, ctx);
         }
      });
   }

   private void surgeStrike(Player owner, LivingEntity victim, double damage) {
      Location at = victim.getLocation();
      this.skyBolt(at);
      at.getWorld().playSound(at, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.8F, 1.4F);
      at.getWorld().playSound(at, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1.0F, 1.2F);
      this.delayedAbilityDamage(owner, victim, damage);
   }

   private static boolean isAxe(ItemStack item) {
      return item != null && item.getType().name().endsWith("_AXE");
   }

   private NamespacedKey proteinDamageKey() {
      return new NamespacedKey(this, "titan_protein_damage");
   }

   private NamespacedKey proteinArmorKey() {
      return new NamespacedKey(this, "titan_protein_armor");
   }

   private void titanTick(Player player) {
      AttributeInstance max = player.getAttribute(Attribute.MAX_HEALTH);
      double maxHealth = max != null ? max.getValue() : 20.0;
      this.passive(player, PotionEffectType.STRENGTH, player.getHealth() / maxHealth < 0.3 ? 1 : 0);
      Player nearest = null;
      double best = 2500.0;

      for (Player other : player.getWorld().getPlayers()) {
         if (this.isEnemy(player, other)) {
            AttributeInstance om = other.getAttribute(Attribute.MAX_HEALTH);
            double omax = om != null ? om.getValue() : 20.0;
            if (!(other.getHealth() / omax >= 0.5)) {
               double d = other.getLocation().distanceSquared(player.getLocation());
               if (!(d > best)) {
                  best = d;
                  nearest = other;
                  this.emitParticle(
                     player, Particle.BLOCK, other.getLocation().add(0.0, 1.0, 0.0), 10, 0.3, 0.5, 0.3, 0.0, Material.REDSTONE_BLOCK.createBlockData()
                  );
               }
            }
         }
      }

      if (nearest != null && player.isSneaking()) {
         Vector to = nearest.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
         Vector look = player.getLocation().getDirection().setY(0);
         String arrow = "o";
         if (to.lengthSquared() > 1.0 && look.lengthSquared() > 1.0E-4) {
            double angle = Math.toDegrees(Math.atan2(look.getX() * to.getZ() - look.getZ() * to.getX(), look.dot(to)));
            arrow = Math.abs(angle) < 30.0 ? "^" : (Math.abs(angle) > 150.0 ? "v" : (angle > 0.0 ? "<" : ">"));
         }

         this.msg(player, String.format("Blood tracker: %s  %.0fm  %s", nearest.getName(), Math.sqrt(best), arrow), NamedTextColor.RED);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onTitanHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
         if (this.activeRings(attacker).contains(TheringssmppluginMod.Ring.TITAN) && !this.isFriend(attacker, victim)) {
            UUID id = attacker.getUniqueId();
            long now = System.currentTimeMillis();
            boolean crit = event.isCritical();
            if (crit) {
               int chain = now - this.critChainAt.getOrDefault(id, 0L) <= 5000L ? this.critChain.getOrDefault(id, 0) + 1 : 1;
               this.critChain.put(id, chain);
               this.critChainAt.put(id, now);
            } else {
               this.critChain.put(id, 0);
            }

            int chain = this.critChain.getOrDefault(id, 0);
            AttributeInstance max = attacker.getAttribute(Attribute.MAX_HEALTH);
            double maxHealth = max != null ? max.getValue() : 20.0;
            double missing = Math.max(0.0, 1.0 - attacker.getHealth() / maxHealth);
            double multiplier = 1.0 + missing * (this.ringParam(TheringssmppluginMod.Ring.TITAN, "lowHealthBonus", 40.0) / 100.0);
            if (chain >= 3) {
               multiplier *= chain >= 5
                  ? this.ringParam(TheringssmppluginMod.Ring.TITAN, "chain5Mult", 1.3)
                  : this.ringParam(TheringssmppluginMod.Ring.TITAN, "chain3Mult", 1.2);
               this.emitParticle(victim.getWorld(), Particle.CRIT, victim.getLocation().add(0.0, 1.0, 0.0), 15, 0.3, 0.5, 0.3, 0.3);
            }

            event.setDamage(event.getDamage() * multiplier);
            TheringssmppluginMod.BoneCrusher crusher = this.boneCrushers.get(id);
            if (crusher != null) {
               if (now > crusher.until) {
                  this.boneCrushers.remove(id);
               } else if (crit && isAxe(attacker.getInventory().getItemInMainHand())) {
                  int hits = crusher.crits.merge(victim.getUniqueId(), 1, Integer::sum);
                  int level = Math.min(3, hits) - 1;
                  victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 600, Math.min(1, level), true, true, true));
                  victim.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 600, level, true, true, true));
                  victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_IRON_GOLEM_DAMAGE, 1.0F, 0.6F);
                  this.msg(attacker, "Bone Crusher: " + hits + "/10", NamedTextColor.RED);
                  if (hits >= 10) {
                     this.boneCrushers.remove(id);
                     this.freeze(victim, 100, TheringssmppluginMod.Ring.TITAN.dust, false);
                     victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 0.5F);
                     this.emitParticle(victim.getWorld(), Particle.EXPLOSION, victim.getLocation().add(0.0, 1.0, 0.0), 1);
                     this.msg(attacker, "Bone Crusher - stunned!", NamedTextColor.DARK_RED);
                  }
               }
            }
         }
      }
   }

   private boolean abilityHeavyLift(Player player) {
      double liftRange = this.param(TheringssmppluginMod.Ability.HEAVY_LIFT, "range", 12.0);
      int liftTicks = (int)Math.round(this.param(TheringssmppluginMod.Ability.HEAVY_LIFT, "seconds", 3.0) * 20.0);
      int slowTicks = Math.max(1, (int)Math.round(this.param(TheringssmppluginMod.Ability.HEAVY_LIFT, "slowSeconds", 30.0) * 20.0));
      LivingEntity target = this.targetInSight(player, liftRange);
      if (target == null) {
         this.msg(player, "Look at an enemy within " + num(liftRange) + " blocks", NamedTextColor.RED);
         return false;
      } else {
         World world = player.getWorld();
         Location base = target.getLocation();
         RayTraceResult ceiling = world.rayTraceBlocks(base.clone().add(0.0, target.getHeight(), 0.0), new Vector(0, 1, 0), 4.0, FluidCollisionMode.NEVER, true);
         double height = ceiling == null ? 4.0 : Math.max(0.0, ceiling.getHitPosition().getY() - (base.getY() + target.getHeight()) - 0.1);
         if (height < 1.0) {
            this.msg(player, "No room to lift them", NamedTextColor.RED);
            return false;
         } else {
            UUID targetId = target.getUniqueId();
            Location lifted = base.clone().add(0.0, height, 0.0);
            target.teleport(lifted);
            this.freeze(target, liftTicks + 10, TheringssmppluginMod.Ring.TITAN.dust, false);
            this.liftedUntil.put(targetId, System.currentTimeMillis() + liftTicks * 50L);
            world.playSound(base, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.2F, 0.7F);
            this.dustLine(base.clone().add(0.0, 0.2, 0.0), lifted, TheringssmppluginMod.Ring.TITAN.dust);
            if (target instanceof Player victim) {
               victim.sendActionBar(Component.text("You are lifted! You can only eat a golden apple.", NamedTextColor.RED));
            }

            this.later(() -> {
               this.liftedUntil.remove(targetId);
               this.releaseFrozen(targetId);
               if (target.isValid() && !target.isDead()) {
                  Vector dir = player.isOnline() ? player.getLocation().getDirection() : target.getLocation().getDirection();
                  dir.setY(0);
                  if (dir.lengthSquared() < 1.0E-4) {
                     dir = new Vector(0, 0, 1);
                  }

                  target.setVelocity(dir.normalize().multiply(1.6).setY(0.5));
                  target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, slowTicks, 1, true, true, true));
                  target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, slowTicks, 0, true, true, true));
                  target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1.2F, 0.6F);
                  this.emitParticle(target.getWorld(), Particle.EXPLOSION, target.getLocation().add(0.0, 1.0, 0.0), 1);
               }
            }, liftTicks);
            this.msg(player, "Heavy Lift!", NamedTextColor.RED);
            return true;
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onLiftedInteract(PlayerInteractEvent event) {
      Long until = this.liftedUntil.get(event.getPlayer().getUniqueId());
      if (until != null && until >= System.currentTimeMillis()) {
         ItemStack held = event.getItem();
         if (held == null
            || held.getType() != Material.GOLDEN_APPLE && held.getType() != Material.ENCHANTED_GOLDEN_APPLE
            || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
         } else {
            event.setUseInteractedBlock(Result.DENY);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST,
      ignoreCancelled = true
   )
   public void onLiftedAttack(EntityDamageByEntityEvent event) {
      Long until = this.liftedUntil.get(event.getDamager().getUniqueId());
      if (until != null && until >= System.currentTimeMillis()) {
         event.setCancelled(true);
      }
   }

   private boolean abilityProteinShake(Player var1) {
      return TitanPunch.cast(this, var1);
   }

   private void removeProtein(Player player) {
      this.proteinUntil.remove(player.getUniqueId());
      AttributeInstance damage = player.getAttribute(Attribute.ATTACK_DAMAGE);
      AttributeInstance armor = player.getAttribute(Attribute.ARMOR);

      for (AttributeInstance instance : new AttributeInstance[]{damage, armor}) {
         if (instance != null) {
            for (AttributeModifier modifier : (Iterable<AttributeModifier>)(Iterable<?>)(new ArrayList(instance.getModifiers()))) {
               if (modifier.getKey().equals(this.proteinDamageKey()) || modifier.getKey().equals(this.proteinArmorKey())) {
                  instance.removeModifier(modifier);
               }
            }
         }
      }
   }

   private boolean abilityBoneCrusher(Player player) {
      UUID id = player.getUniqueId();
      TheringssmppluginMod.BoneCrusher crusher = new TheringssmppluginMod.BoneCrusher(System.currentTimeMillis() + 60000L);
      this.boneCrushers.put(id, crusher);
      this.later(() -> {
         if (this.boneCrushers.get(id) == crusher) {
            this.boneCrushers.remove(id);
            Player online = Bukkit.getPlayer(id);
            if (online != null) {
               this.msg(online, "Bone Crusher faded", NamedTextColor.RED);
            }
         }
      }, 1200L);
      Location at = player.getLocation();
      player.getWorld().playSound(at, Sound.ENTITY_IRON_GOLEM_REPAIR, 1.0F, 0.5F);
      player.getWorld().playSound(at, Sound.ENTITY_WITHER_BREAK_BLOCK, 0.8F, 0.6F);
      this.shockRing(at, 4.0, TheringssmppluginMod.Ring.TITAN.dust);
      this.msg(player, "Bone Crusher! Land axe crits for 60s", NamedTextColor.DARK_RED);
      return true;
   }

   private void surgeTick(Player player) {
      this.passive(player, PotionEffectType.SPEED, player.isSprinting() ? 1 : 0);
      if (player.getVehicle() instanceof LivingEntity mount) {
         mount.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false, false));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onSurgeHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
         if (this.activeRings(attacker).contains(TheringssmppluginMod.Ring.SURGE) && !this.isFriend(attacker, victim)) {
            UUID id = attacker.getUniqueId();
            long now = System.currentTimeMillis();
            int combo = now - this.surgeComboAt.getOrDefault(id, 0L) <= 3000L ? this.surgeCombo.getOrDefault(id, 0) + 1 : 1;
            this.surgeCombo.put(id, combo);
            this.surgeComboAt.put(id, now);
            if (combo >= 3) {
               attacker.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 80, combo >= 6 ? 1 : 0, true, false, true));
               this.dust(attacker.getLocation().add(0.0, 1.0, 0.0), TheringssmppluginMod.Ring.SURGE.dust, 6, 0.4);
            }

            if (this.rollProc(attacker, "surge_lightning", 0.05)) {
               double var10003 = this.ringParam(TheringssmppluginMod.Ring.SURGE, "lightningHearts", 2.0) * 2.0;
               RingDamage.hint("Surge Lightning");
               this.surgeStrike(attacker, victim, var10003);
            }
         }
      }
   }

   private boolean abilityQuickHands(Player player) {
      player.addPotionEffect(
         new PotionEffect(
            PotionEffectType.HASTE,
            (int)(this.param(TheringssmppluginMod.Ability.QUICK_HANDS, "seconds", 30.0) * 20.0 * this.durMult(TheringssmppluginMod.Ability.QUICK_HANDS)),
            this.paramInt(TheringssmppluginMod.Ability.QUICK_HANDS, "level", 2) - 1,
            true,
            false,
            true
         )
      );
      Location at = player.getLocation().add(0.0, 1.0, 0.0);
      player.getWorld().playSound(at, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0F, 1.8F);
      this.emitParticle(player.getWorld(), Particle.ELECTRIC_SPARK, at, 25, 0.4, 0.6, 0.4, 0.2);
      this.msg(
         player,
         "Quick Hands! Haste "
            + this.paramInt(TheringssmppluginMod.Ability.QUICK_HANDS, "level", 2)
            + " for "
            + num(this.param(TheringssmppluginMod.Ability.QUICK_HANDS, "seconds", 30.0))
            + "s",
         NamedTextColor.AQUA
      );
      return true;
   }

   private boolean abilityFlashStep(Player player) {
      UUID id = player.getUniqueId();
      int maxCharges = this.paramInt(TheringssmppluginMod.Ability.FLASH_STEP, "charges", 2);
      long rechargeMs = Math.round(this.param(TheringssmppluginMod.Ability.FLASH_STEP, "recharge", 10.0) * 1000.0);
      int delayTicks = (int)Math.round(this.param(TheringssmppluginMod.Ability.FLASH_STEP, "delay", 1.0) * 20.0);
      TheringssmppluginMod.FlashCharges fc = this.flashCharges.computeIfAbsent(id, k -> new TheringssmppluginMod.FlashCharges());
      if (fc.charges > maxCharges) {
         fc.charges = maxCharges;
      }

      long now = System.currentTimeMillis();
      if (this.noCooldown.contains(id)) {
         fc.charges = maxCharges;
      }

      while (fc.charges < maxCharges && fc.nextAt <= now) {
         fc.charges++;
         fc.nextAt = fc.nextAt + this.cd(player, rechargeMs);
      }

      if (fc.charges >= maxCharges) {
         fc.nextAt = 0L;
      }

      if (fc.charges <= 0) {
         this.msg(player, String.format("Flash Step recharging (%.1fs)", (fc.nextAt - now) / 1000.0), NamedTextColor.RED);
         return false;
      } else {
         LivingEntity target = this.targetInSight(player, 30.0);
         if (target == null) {
            this.msg(player, "Look at an enemy within 30 blocks", NamedTextColor.RED);
            return false;
         } else {
            if (fc.charges == maxCharges) {
               fc.nextAt = now + this.cd(player, rechargeMs);
            }

            fc.charges--;
            this.msg(player, "Flash Step! Charges left: " + fc.charges, NamedTextColor.AQUA);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.0F, 1.6F);
            this.timed(2, delayTicks + 2, age -> {
               if (player.isOnline() && !player.isDead() && target.isValid() && !target.isDead()) {
                  Location dest = this.behindOf(target);
                  this.circle(dest, 0.9, TheringssmppluginMod.Ring.SURGE.dust);
                  this.emitParticle(dest.getWorld(), Particle.END_ROD, dest.clone().add(0.0, 1.0, 0.0), 2, 0.1, 0.6, 0.1, 0.01);
                  this.emitParticle(dest.getWorld(), Particle.ELECTRIC_SPARK, dest.clone().add(0.0, 1.0, 0.0), 4, 0.3, 0.6, 0.3, 0.1);
                  if (age >= delayTicks - 2) {
                     Location from = player.getLocation();
                     Location landing = this.isSafeSpot(dest) ? dest : this.findSafeNear(dest, 2);
                     if (landing == null) {
                        landing = target.getLocation();
                     }

                     Vector face = target.getLocation().toVector().subtract(landing.toVector());
                     landing.setDirection(face.lengthSquared() > 1.0E-4 ? face : player.getLocation().getDirection());
                     player.teleport(landing);
                     this.emitParticle(from.getWorld(), Particle.ELECTRIC_SPARK, from.clone().add(0.0, 1.0, 0.0), 30, 0.3, 0.6, 0.3, 0.3);
                     landing.getWorld().playSound(landing, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.6F);
                     RingDamage.hint("FLASH_STEP");
                     this.surgeStrike(player, target, 4.0);
                     return false;
                  } else {
                     return true;
                  }
               } else {
                  fc.charges = Math.min(maxCharges, fc.charges + 1);
                  return false;
               }
            });
            return false;
         }
      }
   }

   private Location behindOf(LivingEntity target) {
      Vector facing = target.getLocation().getDirection().setY(0);
      if (facing.lengthSquared() < 1.0E-4) {
         facing = new Vector(0, 0, 1);
      }

      return target.getLocation().clone().subtract(facing.normalize().multiply(1.5));
   }

   private boolean abilityImFaster(Player player) {
      UUID id = player.getUniqueId();
      if (!this.stormRunning.add(id)) {
         this.msg(player, "Your storm is already raging", NamedTextColor.RED);
         return false;
      } else {
         World world = player.getWorld();
         Chunk chunk = player.getLocation().getChunk();
         int cx = chunk.getX() * 16;
         int cz = chunk.getZ() * 16;
         double cloudY = Math.min((double)(world.getMaxHeight() - 2), player.getLocation().getY() + 18.0);
         world.playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 2.0F, 0.6F);
         Title title = Title.title(
            Component.text("I'M FASTER", NamedTextColor.AQUA, new TextDecoration[]{TextDecoration.BOLD}),
            Component.text("A storm rolls over the chunk", NamedTextColor.GRAY)
         );

         for (Entity e : chunk.getEntities()) {
            if (e instanceof Player p) {
               p.showTitle(title);
            }
         }

         this.timed(
            10,
            1800,
            age -> {
               if (player.isOnline() && !player.isDead()) {
                  if (age + 10 >= 1800) {
                     this.stormRunning.remove(id);
                     world.playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0F, 1.2F);
                     return false;
                  } else {
                     for (int i = 0; i < 24; i++) {
                        this.emitParticle(
                           world,
                           Particle.LARGE_SMOKE,
                           new Location(world, cx + RANDOM.nextDouble() * 16.0, cloudY + RANDOM.nextDouble() * 2.0, cz + RANDOM.nextDouble() * 16.0),
                           1,
                           0.0,
                           0.0,
                           0.0,
                           0.0
                        );
                     }

                     if (age % 40 == 0) {
                        world.playSound(player.getLocation(), Sound.WEATHER_RAIN, 0.6F, 1.0F);
                     }

                     boolean strikeRound = age > 0 && age % 300 == 0;

                     for (Entity ex : chunk.getEntities()) {
                        if (ex instanceof LivingEntity living && this.isEnemy(player, living)) {
                           living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 1, true, false, true));
                           living.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 30, 1, true, false, true));
                           if (strikeRound && RANDOM.nextDouble() < 0.3) {
                              RingDamage.hint("IM_FASTER");
                              this.surgeStrike(player, living, 6.0);
                           }
                        }
                     }

                     return true;
                  }
               } else {
                  this.stormRunning.remove(id);
                  return false;
               }
            }
         );
         this.msg(player, "I'm Faster! Storm for 90s", NamedTextColor.AQUA);
         return true;
      }
   }

   private void fortuneTick(Player player) {
      this.passive(player, PotionEffectType.HERO_OF_THE_VILLAGE, 2);
      this.passive(player, PotionEffectType.LUCK, 4);
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onFortuneDrops(BlockDropItemEvent event) {
      Player player = event.getPlayer();
      if (this.activeRings(player).contains(TheringssmppluginMod.Ring.FORTUNE)) {
         Material mined = event.getBlockState().getType();
         boolean debris = mined == Material.ANCIENT_DEBRIS;
         if (debris || mined.name().endsWith("_ORE")) {
            if (debris) {
               for (Item drop : event.getItems()) {
                  ItemStack stack = drop.getItemStack();
                  if (stack.getType() == Material.ANCIENT_DEBRIS) {
                     drop.setItemStack(new ItemStack(Material.NETHERITE_SCRAP, stack.getAmount() * 2));
                  }
               }
            }

            if (this.rollProc(player, "fortune_ore", 0.05, 0.05, 2000L)) {
               for (Item dropx : event.getItems()) {
                  ItemStack stack = dropx.getItemStack();
                  stack.setAmount(Math.min(stack.getMaxStackSize(), stack.getAmount() * 2));
                  dropx.setItemStack(stack);
               }

               Location at = event.getBlock().getLocation().add(0.5, 0.5, 0.5);
               this.emitParticle(at.getWorld(), Particle.HAPPY_VILLAGER, at, 12, 0.4, 0.4, 0.4, 0.0);
               this.dust(at, TheringssmppluginMod.Ring.FORTUNE.dust, 15, 0.4);
               this.msg(player, "Double drops!", NamedTextColor.YELLOW);
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onFortuneExp(PlayerExpChangeEvent event) {
      if (event.getAmount() > 0 && this.activeRings(event.getPlayer()).contains(TheringssmppluginMod.Ring.FORTUNE)) {
         event.setAmount((int)Math.ceil(event.getAmount() * this.ringParam(TheringssmppluginMod.Ring.FORTUNE, "expMultiplier", 1.5)));
      }
   }

   private Inventory pouchOf(Player player) {
      return this.pouches.computeIfAbsent(player.getUniqueId(), id -> {
         Inventory inv = Bukkit.createInventory(null, 9, Component.text("Lucky Pouch", NamedTextColor.YELLOW));
         List<?> saved = this.getConfig().getList("pouch." + id);
         if (saved != null) {
            for (int i = 0; i < Math.min(9, saved.size()); i++) {
               if (saved.get(i) instanceof ItemStack stack) {
                  inv.setItem(i, stack);
               }
            }
         }

         return inv;
      });
   }

   private void savePouches() {
      for (Entry<UUID, Inventory> entry : this.pouches.entrySet()) {
         this.getConfig().set("pouch." + entry.getKey(), Arrays.asList(entry.getValue().getContents()));
      }

      this.saveConfig();
   }

   @EventHandler
   public void onPouchClose(InventoryCloseEvent event) {
      if (this.pouches.containsValue(event.getInventory())) {
         this.savePouches();
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onPouchSwap(PlayerSwapHandItemsEvent event) {
      Player player = event.getPlayer();
      if (player.isSneaking() && this.activeRings(player).contains(TheringssmppluginMod.Ring.FORTUNE)) {
         event.setCancelled(true);
         player.openInventory(this.pouchOf(player));
         player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5F, 1.8F);
      }
   }

   private boolean abilityExpThrow(Player player) {
      int cost = this.paramInt(TheringssmppluginMod.Ability.EXP_THROW, "levelCost", 1);
      if (player.getLevel() < cost) {
         this.msg(player, "You need at least " + cost + " level(s) of experience", NamedTextColor.RED);
         return false;
      } else {
         player.setLevel(player.getLevel() - cost);
         World world = player.getWorld();
         Location eye = player.getEyeLocation();
         Vector dir = eye.getDirection().normalize();
         Location cur = eye.clone().add(dir.clone().multiply(1.0));
         ItemDisplay orb = (ItemDisplay)world.spawn(cur, ItemDisplay.class, e -> {
            e.setItemStack(new ItemStack(Material.EXPERIENCE_BOTTLE));
            e.setBillboard(Billboard.CENTER);
            e.setBrightness(new Brightness(15, 15));
            e.setPersistent(false);
            e.setTeleportDuration(1);
         });
         world.playSound(eye, Sound.ENTITY_EXPERIENCE_BOTTLE_THROW, 1.2F, 1.0F);
         Vector step = dir.clone().multiply(1.2);
         this.timed(1, 40, age -> {
            if (!orb.isValid()) {
               return false;
            } else {
               cur.add(step);
               boolean blocked = !cur.getBlock().isPassable();
               LivingEntity hit = null;

               for (LivingEntity target : world.getNearbyLivingEntities(cur, 1.2)) {
                  if (this.isEnemy(player, target)) {
                     hit = target;
                     break;
                  }
               }

               orb.teleport(cur);
               this.emitParticle(world, Particle.HAPPY_VILLAGER, cur, 2, 0.1, 0.1, 0.1, 0.0);
               if (hit != null) {
                  RingDamage.hint("EXP_THROW");
                  this.abilityDamage(player, hit, 6.0);
                  this.emitParticle(world, Particle.HAPPY_VILLAGER, cur, 25, 0.4, 0.4, 0.4, 0.0);
                  world.playSound(cur, Sound.ENTITY_EXPERIENCE_BOTTLE_THROW, 1.0F, 0.6F);
                  world.playSound(cur, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 0.5F);
                  orb.remove();
                  return false;
               } else if (blocked) {
                  this.emitParticle(world, Particle.HAPPY_VILLAGER, cur, 12, 0.3, 0.3, 0.3, 0.0);
                  orb.remove();
                  return false;
               } else if (age >= 38) {
                  orb.remove();
                  return false;
               } else {
                  return true;
               }
            }
         });
         return true;
      }
   }

   private static String ringShortName(TheringssmppluginMod.Ring ring) {
      return ring.displayName.replace(" Ring", "");
   }

   private Component reelsText(TheringssmppluginMod.Ring[] reels) {
      Component out = Component.text("[ ", NamedTextColor.GRAY);

      for (int i = 0; i < reels.length; i++) {
         if (i > 0) {
            out = out.append(Component.text(" | ", NamedTextColor.GRAY));
         }

         out = out.append(Component.text(ringShortName(reels[i]), reels[i].color, new TextDecoration[]{TextDecoration.BOLD}));
      }

      return out.append(Component.text(" ]", NamedTextColor.GRAY));
   }

   private TheringssmppluginMod.Ring[] spinReels() {
      List<TheringssmppluginMod.Ring> all = new ArrayList<>(LEVEL_MODEL_RINGS);
      return new TheringssmppluginMod.Ring[]{all.get(RANDOM.nextInt(all.size())), all.get(RANDOM.nextInt(all.size())), all.get(RANDOM.nextInt(all.size()))};
   }

   private static int sevens(TheringssmppluginMod.Ring[] reels) {
      int n = 0;

      for (TheringssmppluginMod.Ring r : reels) {
         if (r == TheringssmppluginMod.Ring.FORTUNE) {
            n++;
         }
      }

      return n;
   }

   private void showReels(Player player, TheringssmppluginMod.Ring[] reels, Component subtitle) {
      player.sendActionBar(this.reelsText(reels).append(Component.text("  ")).append(subtitle));
   }

   private ItemStack ringIcon(TheringssmppluginMod.Ring ring) {
      return this.ringIcons.computeIfAbsent(ring, this::createRing).clone();
   }

   private BlockDisplay slotBox(Location origin, Quaternionf face, BlockData data, float cx, float cy, float cz, float w, float h, float d) {
      Vector3f translation = new Vector3f(cx - w / 2.0F, cy - h / 2.0F, cz - d / 2.0F);
      face.transform(translation);
      BlockDisplay display = (BlockDisplay)origin.getWorld().spawn(origin, BlockDisplay.class, e -> {
         e.setBlock(data);
         e.setBrightness(new Brightness(15, 15));
         e.setPersistent(false);
         e.setTeleportDuration(4);
         e.setTransformation(new Transformation(translation, new Quaternionf(face), new Vector3f(w, h, d), new Quaternionf()));
      });
      this.slotEntities.add(display);
      this.slotSpecs.put(display, new float[]{cx, cy, cz, w, h, d});
      return display;
   }

   private void reposeSlotBox(BlockDisplay display, Quaternionf face) {
      float[] sp = this.slotSpecs.get(display);
      if (sp != null && display.isValid()) {
         Vector3f translation = new Vector3f(sp[0] - sp[3] / 2.0F, sp[1] - sp[4] / 2.0F, sp[2] - sp[5] / 2.0F);
         face.transform(translation);
         display.setInterpolationDelay(0);
         display.setInterpolationDuration(3);
         display.setTransformation(new Transformation(translation, new Quaternionf(face), new Vector3f(sp[3], sp[4], sp[5]), new Quaternionf()));
      }
   }

   private static void poseLever(BlockDisplay part, Quaternionf face, Vector3f pivot, float angle, Vector3f min, Vector3f size, int ticks) {
      Quaternionf rotation = new Quaternionf(face).rotateX(angle);
      Vector3f translation = new Vector3f(min);
      rotation.transform(translation);
      Vector3f p = new Vector3f(pivot);
      face.transform(p);
      translation.add(p);
      part.setInterpolationDelay(0);
      part.setInterpolationDuration(ticks);
      part.setTransformation(new Transformation(translation, rotation, new Vector3f(size), new Quaternionf()));
   }

   private ItemDisplay slotReel(Location at) {
      ItemDisplay reel = (ItemDisplay)at.getWorld().spawn(at, ItemDisplay.class, e -> {
         e.setItemStack(this.ringIcon(TheringssmppluginMod.Ring.FORTUNE));
         e.setItemDisplayTransform(ItemDisplayTransform.FIXED);
         e.setBillboard(Billboard.VERTICAL);
         e.setBrightness(new Brightness(15, 15));
         e.setPersistent(false);
         e.setTeleportDuration(4);
         e.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(0.55F, 0.55F, 0.55F), new Quaternionf()));
      });
      this.slotEntities.add(reel);
      return reel;
   }

   private static void reelPose(ItemDisplay reel, float angle, float scale) {
      reel.setInterpolationDelay(0);
      reel.setInterpolationDuration(2);
      reel.setTransformation(new Transformation(new Vector3f(), new Quaternionf().rotateX(angle), new Vector3f(scale, scale, scale), new Quaternionf()));
   }

   private void removeSlotParts(List<Entity> parts) {
      for (Entity part : parts) {
         part.remove();
         this.slotEntities.remove(part);
         if (part instanceof BlockDisplay bd) {
            this.slotSpecs.remove(bd);
         }
      }

      parts.clear();
   }

   private void slotMachine(LivingEntity gambler, TheringssmppluginMod.Ring[] result, Runnable done) {
      Vector ahead = gambler.getLocation().getDirection().setY(0);
      if (ahead.lengthSquared() < 1.0E-4) {
         ahead = new Vector(0, 0, 1);
      }

      ahead.normalize();
      Location origin = gambler.getLocation().add(ahead.clone().multiply(3.0)).add(0.0, 0.25, 0.0);
      origin.setYaw(0.0F);
      origin.setPitch(0.0F);
      Quaternionf face = new Quaternionf().rotationY((float)Math.atan2(-ahead.getX(), -ahead.getZ()));
      List<Entity> parts = new ArrayList<>();
      List<Vector> offsets = new ArrayList<>();
      Consumer<BlockDisplay> box = d -> {
         parts.add(d);
         offsets.add(new Vector(0, 0, 0));
      };
      Barrel barrel = (Barrel)Material.BARREL.createBlockData();
      barrel.setFacing(BlockFace.UP);
      TrapDoor plate = (TrapDoor)Material.IRON_TRAPDOOR.createBlockData();
      plate.setOpen(true);
      plate.setFacing(BlockFace.EAST);
      box.accept(this.slotBox(origin, face, Material.STRIPPED_DARK_OAK_LOG.createBlockData(), 0.0F, 0.4F, 0.0F, 2.2F, 0.8F, 1.0F));
      box.accept(this.slotBox(origin, face, Material.DARK_OAK_PLANKS.createBlockData(), 0.0F, 0.875F, 0.05F, 2.2F, 0.15F, 1.1F));
      box.accept(this.slotBox(origin, face, barrel, -1.0F, 1.5F, 0.0F, 0.2F, 1.1F, 1.0F));
      box.accept(this.slotBox(origin, face, barrel, 1.0F, 1.5F, 0.0F, 0.2F, 1.1F, 1.0F));
      box.accept(this.slotBox(origin, face, Material.BLACK_CONCRETE.createBlockData(), 0.0F, 1.5F, -0.4F, 1.8F, 1.1F, 0.1F));
      box.accept(this.slotBox(origin, face, Material.DARK_OAK_PLANKS.createBlockData(), 0.0F, 2.275F, 0.0F, 2.2F, 0.45F, 1.0F));
      box.accept(this.slotBox(origin, face, plate, 1.6F, 1.45F, 0.0F, 1.0F, 1.0F, 0.7F));
      Vector3f pivot = new Vector3f(1.35F, 1.45F, 0.0F);
      box.accept(this.slotBox(origin, face, Material.POLISHED_ANDESITE.createBlockData(), 1.36F, 1.45F, 0.0F, 0.14F, 0.22F, 0.22F));
      Vector3f rodMin = new Vector3f(-0.035F, -0.05F, -0.035F);
      Vector3f rodSize = new Vector3f(0.07F, 0.65F, 0.07F);
      Vector3f knobMin = new Vector3f(-0.1F, 0.55F, -0.1F);
      Vector3f knobSize = new Vector3f(0.2F, 0.2F, 0.2F);
      BlockDisplay rod = this.slotBox(origin, face, Material.IRON_BLOCK.createBlockData(), 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      BlockDisplay knob = this.slotBox(origin, face, Material.RED_CONCRETE.createBlockData(), 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      this.slotSpecs.remove(rod);
      this.slotSpecs.remove(knob);
      float[] leverAngle = new float[]{0.0F};
      box.accept(rod);
      box.accept(knob);
      poseLever(rod, face, pivot, 0.0F, rodMin, rodSize, 0);
      poseLever(knob, face, pivot, 0.0F, knobMin, knobSize, 0);
      Vector3f signLocal = new Vector3f(0.0F, 2.28F, 0.56F);
      Vector3f signSpot = new Vector3f(signLocal);
      face.transform(signSpot);
      TextDisplay label = (TextDisplay)origin.getWorld().spawn(origin.clone().add(signSpot.x, signSpot.y, signSpot.z), TextDisplay.class, e -> {
         e.text(Component.text("SLOTS", NamedTextColor.GOLD, new TextDecoration[]{TextDecoration.BOLD}));
         e.setBillboard(Billboard.VERTICAL);
         e.setBrightness(new Brightness(15, 15));
         e.setPersistent(false);
         e.setTeleportDuration(4);
         e.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
         e.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(1.6F, 1.6F, 1.6F), new Quaternionf()));
      });
      this.slotEntities.add(label);
      parts.add(label);
      Vector signOffset = new Vector(signSpot.x, signSpot.y, signSpot.z);
      offsets.add(signOffset);
      List<TheringssmppluginMod.Ring> all = new ArrayList<>(LEVEL_MODEL_RINGS);
      ItemDisplay[] reels = new ItemDisplay[3];
      Vector[] reelOffset = new Vector[3];
      Vector3f[] reelLocal = new Vector3f[3];

      for (int i = 0; i < 3; i++) {
         Vector3f spot = new Vector3f((i - 1) * 0.6F, 1.5F, 0.0F);
         reelLocal[i] = new Vector3f(spot);
         face.transform(spot);
         reelOffset[i] = new Vector(spot.x, spot.y, spot.z);
         reels[i] = this.slotReel(origin.clone().add(reelOffset[i]));
         reels[i].setItemStack(this.ringIcon(all.get(RANDOM.nextInt(all.size()))));
         parts.add(reels[i]);
         offsets.add(reelOffset[i]);
      }

      origin.getWorld().playSound(origin, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0F, 0.8F);
      float[] facing = new float[]{Float.NaN};
      float[] angle = new float[3];
      this.later(() -> this.removeSlotParts(parts), 80L);
      this.timed(2, 76, age -> {
         if (gambler.isValid() && !gambler.isDead() && gambler.getWorld().equals(origin.getWorld()) && age < 70) {
            double dx = gambler.getLocation().getX() - origin.getX();
            double dz = gambler.getLocation().getZ() - origin.getZ();
            if (dx * dx + dz * dz > 0.04) {
               float want = (float)Math.atan2(dx, dz);
               float diff = Math.abs((want - facing[0] + (float) (Math.PI * 3)) % (float) (Math.PI * 2) - (float) Math.PI);
               if (Float.isNaN(facing[0]) || diff > 0.06F) {
                  facing[0] = want;
                  face.rotationY(want);

                  for (Entity part : parts) {
                     if (part instanceof BlockDisplay bd) {
                        this.reposeSlotBox(bd, face);
                     }
                  }

                  Vector3f sp = new Vector3f(signLocal);
                  face.transform(sp);
                  signOffset.setX(sp.x).setY(sp.y).setZ(sp.z);

                  for (int i = 0; i < 3; i++) {
                     Vector3f rp = new Vector3f(reelLocal[i]);
                     face.transform(rp);
                     reelOffset[i].setX(rp.x).setY(rp.y).setZ(rp.z);
                  }

                  poseLever(rod, face, pivot, leverAngle[0], rodMin, rodSize, 3);
                  poseLever(knob, face, pivot, leverAngle[0], knobMin, knobSize, 3);
               }
            }

            if (age % 4 == 0) {
               Location bobbed = origin.clone().add(0.0, Math.sin(age * 0.12) * 0.07, 0.0);

               for (int i = 0; i < parts.size(); i++) {
                  parts.get(i).teleport(bobbed.clone().add(offsets.get(i)));
               }
            }

            if (age == 4) {
               leverAngle[0] = 1.83F;
               poseLever(rod, face, pivot, 1.83F, rodMin, rodSize, 6);
               poseLever(knob, face, pivot, 1.83F, knobMin, knobSize, 6);
               origin.getWorld().playSound(origin, Sound.BLOCK_LEVER_CLICK, 1.0F, 0.8F);
            } else if (age == 14) {
               leverAngle[0] = 0.0F;
               poseLever(rod, face, pivot, 0.0F, rodMin, rodSize, 8);
               poseLever(knob, face, pivot, 0.0F, knobMin, knobSize, 8);
               origin.getWorld().playSound(origin, Sound.BLOCK_LEVER_CLICK, 1.0F, 1.1F);
            }

            for (int i = 0; i < 3; i++) {
               if (age >= 8 && age < REEL_LOCK[i]) {
                  angle[i] += 2.0944F;
                  reels[i].setItemStack(this.ringIcon(all.get(RANDOM.nextInt(all.size()))));
                  reelPose(reels[i], angle[i], 0.55F);
               } else if (age == REEL_LOCK[i]) {
                  reels[i].setItemStack(this.ringIcon(result[i]));
                  reelPose(reels[i], 0.0F, 0.7F);
                  origin.getWorld().playSound(origin, Sound.BLOCK_NOTE_BLOCK_CHIME, 1.0F, 0.8F + i * 0.25F);
                  this.emitParticle(origin.getWorld(), Particle.ELECTRIC_SPARK, origin.clone().add(reelOffset[i]), 8, 0.2, 0.2, 0.2, 0.1);
               } else if (age == REEL_LOCK[i] + 4) {
                  reelPose(reels[i], 0.0F, 0.55F);
               }
            }

            if (age >= 8 && age < REEL_LOCK[2] && age % 4 == 0) {
               origin.getWorld().playSound(origin, Sound.BLOCK_NOTE_BLOCK_HAT, 0.5F, 1.0F + age / 60.0F);
            }

            if (age == REEL_LOCK[2]) {
               if (sevens(result) == 3) {
                  origin.getWorld().playSound(origin, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.2F, 1.0F);
                  this.emitParticle(origin.getWorld(), Particle.TOTEM_OF_UNDYING, origin.clone().add(reelOffset[1]), 40, 0.8, 0.5, 0.2, 0.3);
                  label.text(Component.text("777 JACKPOT", NamedTextColor.GOLD, new TextDecoration[]{TextDecoration.BOLD}));
               }

               done.run();
            }

            return true;
         } else {
            this.removeSlotParts(parts);
            return false;
         }
      });
   }

   private void fortuneBuff(Player player, int which, double scale) {
      switch (which) {
         case 0:
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, (int)(900.0 * scale), 2, true, true, true));
            break;
         case 1:
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, (int)(200.0 * scale), 4, true, true, true));
            break;
         default:
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, (int)(600.0 * scale), 1, true, true, true));
      }
   }

   private boolean abilityDumbWays(Player var1) {
      return FortuneBoost.start(this, var1);
   }

   private void dumbWayToDie(Player owner, LivingEntity victim) {
      World world = victim.getWorld();
      Location head = victim.getLocation().add(0.0, victim.getHeight(), 0.0);
      int kind = RANDOM.nextInt(5);
      String text;
      Material fall;
      double damage;
      switch (kind) {
         case 0:
            fall = Material.ANVIL;
            damage = 8.0;
            text = "got flattened by an anvil";
            break;
         case 1:
            fall = Material.FLOWER_POT;
            damage = 3.0;
            text = "was hit by a flowerpot";
            break;
         case 2:
            fall = Material.MELON;
            damage = 4.0;
            text = "was beaned by a falling melon";
            break;
         case 3:
            fall = null;
            damage = 2.0;
            text = "tripped over their own shoelaces";
            break;
         default:
            fall = null;
            damage = 3.0;
            text = "slipped on a banana peel";
      }

      double dmg = Math.min(8.0, damage);
      if (victim instanceof Player victimPlayer) {
         victimPlayer.sendActionBar(Component.text("Dumb way to die: " + text, NamedTextColor.YELLOW));
      }

      if (fall != null) {
         Location start = head.clone().add(0.0, 8.0, 0.0);
         BlockDisplay prop = (BlockDisplay)world.spawn(start, BlockDisplay.class, d -> {
            d.setBlock(fall.createBlockData());
            d.setPersistent(false);
            d.setTeleportDuration(1);
            d.setTransformation(new Transformation(new Vector3f(-0.4F, -0.4F, -0.4F), new Quaternionf(), new Vector3f(0.8F, 0.8F, 0.8F), new Quaternionf()));
         });
         world.playSound(victim.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.4F);
         this.timed(1, 12, age -> {
            if (!prop.isValid()) {
               return false;
            } else {
               Location at = start.clone().add(0.0, -(age + 1) * 0.65, 0.0);
               if (victim.isValid()) {
                  at.setX(victim.getLocation().getX());
                  at.setZ(victim.getLocation().getZ());
               }

               prop.teleport(at);
               if (age >= 9 || victim.isValid() && at.getY() <= victim.getLocation().getY() + victim.getHeight()) {
                  prop.remove();
                  if (victim.isValid() && !victim.isDead()) {
                     victim.setNoDamageTicks(0);
                     RingDamage.hint("DUMB_WAYS");
                     this.abilityDamage(owner, victim, dmg);
                     world.playSound(victim.getLocation(), fall == Material.ANVIL ? Sound.BLOCK_ANVIL_LAND : Sound.BLOCK_GLASS_BREAK, 1.2F, 1.0F);
                     this.emitParticle(world, Particle.BLOCK, victim.getLocation().add(0.0, 1.0, 0.0), 25, 0.4, 0.5, 0.4, 0.0, fall.createBlockData());
                  }

                  return false;
               } else {
                  return true;
               }
            }
         });
      } else {
         Vector forward = victim.getLocation().getDirection().setY(0);
         if (forward.lengthSquared() < 0.01) {
            forward = new Vector(0, 0, 1);
         }

         victim.setVelocity(forward.normalize().multiply(0.7).setY(0.25));
         world.playSound(victim.getLocation(), Sound.ENTITY_VILLAGER_HURT, 1.0F, 1.5F);
         world.playSound(victim.getLocation(), Sound.ENTITY_PLAYER_SMALL_FALL, 1.0F, 0.8F);
         this.later(() -> {
            if (victim.isValid() && !victim.isDead()) {
               victim.setNoDamageTicks(0);
               RingDamage.hint("DUMB_WAYS");
               this.abilityDamage(owner, victim, dmg);
               this.emitParticle(world, Particle.CLOUD, victim.getLocation().add(0.0, 0.3, 0.0), 10, 0.4, 0.1, 0.4, 0.02);
            }
         }, 10L);
      }

      this.emitParticle(owner.getWorld(), Particle.NOTE, victim.getLocation().add(0.0, 2.2, 0.0), 3, 0.3, 0.2, 0.3, 1.0);
   }

   private boolean abilityGamblingRush(Player player) {
      double radius = this.param(TheringssmppluginMod.Ability.GAMBLING_RUSH, "radius", 12.0);
      Map<LivingEntity, TheringssmppluginMod.Ring[]> rolls = new HashMap<>();

      for (LivingEntity e : player.getWorld().getNearbyLivingEntities(player.getLocation(), radius)) {
         if (!e.equals(player)
            && !(e instanceof ArmorStand)
            && !e.isDead()
            && !(e instanceof Player p && (p.getGameMode() == GameMode.SPECTATOR || p.getGameMode() == GameMode.CREATIVE))
            && !(e.getLocation().distanceSquared(player.getLocation()) > radius * radius)) {
            rolls.put(e, this.spinReels());
         }
      }

      player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.5F, 1.0F);
      this.shockRing(player.getLocation(), radius, TheringssmppluginMod.Ring.FORTUNE.dust);
      this.slotMachine(
         player,
         new TheringssmppluginMod.Ring[]{TheringssmppluginMod.Ring.FORTUNE, TheringssmppluginMod.Ring.FORTUNE, TheringssmppluginMod.Ring.FORTUNE},
         () -> {
            for (int i = 0; i < 3; i++) {
               this.fortuneBuff(player, i, 1.0);
            }

            this.showReels(
               player,
               new TheringssmppluginMod.Ring[]{TheringssmppluginMod.Ring.FORTUNE, TheringssmppluginMod.Ring.FORTUNE, TheringssmppluginMod.Ring.FORTUNE},
               Component.text("JACKPOT 777", NamedTextColor.GOLD)
            );
            player.getWorld().playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
         }
      );

      for (Entry<LivingEntity, TheringssmppluginMod.Ring[]> entry : rolls.entrySet()) {
         LivingEntity victim = entry.getKey();
         TheringssmppluginMod.Ring[] reels = entry.getValue();
         int sevens = sevens(reels);
         double damage = 12.0 * (3 - sevens) / 3.0;
         Runnable resolve = () -> {
            if (victim.isValid() && !victim.isDead()) {
               if (damage > 0.0) {
                  victim.setNoDamageTicks(0);
                  RingDamage.hint("GAMBLING_RUSH");
                  this.abilityDamage(player, victim, damage);
                  this.emitParticle(victim.getWorld(), Particle.DAMAGE_INDICATOR, victim.getLocation().add(0.0, 1.0, 0.0), 8, 0.3, 0.5, 0.3, 0.1);
               }

               if (victim instanceof Player p) {
                  this.showReels(
                     p,
                     reels,
                     damage > 0.0
                        ? Component.text("-" + (int)(damage / 2.0) + " hearts", NamedTextColor.RED)
                        : Component.text("SAFE - 777", NamedTextColor.GOLD)
                  );
               }
            }
         };
         this.slotMachine(victim, reels, resolve);
      }

      this.msg(player, "Gambling Rush! " + rolls.size() + " gamblers", NamedTextColor.GOLD);
      return true;
   }

   private void titanSurgeFortuneCleanup(Player player) {
      UUID id = player.getUniqueId();
      this.removeProtein(player);
      this.boneCrushers.remove(id);
      this.critChain.remove(id);
      this.critChainAt.remove(id);
      this.surgeCombo.remove(id);
      this.surgeComboAt.remove(id);
      this.flashCharges.remove(id);
      this.liftedUntil.remove(id);
      this.stormRunning.remove(id);
      if (this.pouches.containsKey(id)) {
         this.savePouches();
         this.pouches.remove(id);
      }
   }

   private void hexCalmUndead(Player player) {
      for (Entity entity : player.getNearbyEntities(20.0, 10.0, 20.0)) {
         if (entity instanceof Mob mob && UNDEAD.contains(mob.getType()) && player.equals(mob.getTarget())) {
            mob.setTarget(null);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onHexPhase(EntityDamageByEntityEvent event) {
      if (event.getEntity() instanceof Player victim && this.activeRings(victim).contains(TheringssmppluginMod.Ring.HEX)) {
         if (this.rollProc(victim, "hex_phase", 0.1, 0.1, 3000L)) {
            event.setCancelled(true);
            Location at = victim.getLocation().add(0.0, 1.0, 0.0);
            this.emitParticle(victim.getWorld(), Particle.SOUL, at, 12, 0.3, 0.5, 0.3, 0.02);
            this.dust(at, TheringssmppluginMod.Ring.HEX.dust, 10, 0.4);
            victim.getWorld().playSound(at, Sound.ENTITY_ENDERMAN_TELEPORT, 0.6F, 1.6F);
            this.msg(victim, "Phased!", NamedTextColor.DARK_PURPLE);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onHexHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
         if (this.activeRings(attacker).contains(TheringssmppluginMod.Ring.HEX) && !this.isFriend(attacker, victim)) {
            if (this.rollProc(attacker, "hex_potion", 0.05)) {
               PotionEffectType type = HEX_EFFECTS[RANDOM.nextInt(HEX_EFFECTS.length)];
               victim.addPotionEffect(new PotionEffect(type, 60 + RANDOM.nextInt(61), 0, true, true, true));
               this.dust(victim.getLocation().add(0.0, 1.0, 0.0), TheringssmppluginMod.Ring.HEX.dust, 12, 0.4);
            }
         }
      }
   }

   private Attribute waypointAttribute(String name) {
      try {
         return (Attribute)Registry.ATTRIBUTE.get(NamespacedKey.minecraft(name));
      } catch (Throwable var3) {
         return null;
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onCursePunch(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player hunter && event.getEntity() instanceof Player victim) {
         long[] mark = this.curseMarks.get(victim.getUniqueId());
         if (mark != null && hunter.getUniqueId().equals(this.curseOwners.get(victim.getUniqueId()))) {
            if (mark[0] < System.currentTimeMillis()) {
               this.curseMarks.remove(victim.getUniqueId());
               this.curseOwners.remove(victim.getUniqueId());
            } else {
               this.curseMarks.remove(victim.getUniqueId());
               this.curseOwners.remove(victim.getUniqueId());
               long until = System.currentTimeMillis() + 1800000L;
               UUID hunterId = hunter.getUniqueId();
               UUID victimId = victim.getUniqueId();
               this.locatorUntil.put(hunterId, until);
               Attribute transmit = this.waypointAttribute("waypoint_transmit_range");
               Attribute receive = this.waypointAttribute("waypoint_receive_range");
               double oldTransmit = this.setBase(victim, transmit, 6.0E7);
               double oldReceive = this.setBase(hunter, receive, 6.0E7);
               hunter.sendActionBar(Component.text("Locator bar active on " + victim.getName() + " for 30 minutes", NamedTextColor.DARK_PURPLE));
               this.timed(40, 36000, age -> {
                  Player h = Bukkit.getPlayer(hunterId);
                  Player v = Bukkit.getPlayer(victimId);
                  boolean over = this.locatorUntil.getOrDefault(hunterId, 0L) != until || System.currentTimeMillis() >= until || h == null || v == null;
                  if (over) {
                     if (v != null) {
                        this.restoreBase(v, transmit, oldTransmit);
                     }

                     if (h != null) {
                        this.restoreBase(h, receive, oldReceive);
                     }

                     if (this.locatorUntil.getOrDefault(hunterId, 0L) == until) {
                        this.locatorUntil.remove(hunterId);
                     }

                     return false;
                  } else {
                     if (h.getWorld().equals(v.getWorld())) {
                        Vector to = v.getLocation().toVector().subtract(h.getLocation().toVector()).setY(0);
                        double dist = to.length();
                        float yaw = (float)Math.toDegrees(Math.atan2(-to.getX(), to.getZ()));
                        float rel = ((yaw - h.getLocation().getYaw()) % 360.0F + 540.0F) % 360.0F - 180.0F;
                        String arrow = Math.abs(rel) < 25.0F ? "↑" : (Math.abs(rel) > 155.0F ? "↓" : (rel > 0.0F ? "→" : "←"));
                        h.sendActionBar(Component.text(v.getName() + " " + arrow + " " + (int)dist + "m", NamedTextColor.DARK_PURPLE));
                     }

                     return true;
                  }
               });
            }
         }
      }
   }

   private double setBase(Player p, Attribute attribute, double value) {
      if (attribute == null) {
         return -1.0;
      } else {
         AttributeInstance inst = p.getAttribute(attribute);
         if (inst == null) {
            return -1.0;
         } else {
            double old = inst.getBaseValue();
            inst.setBaseValue(value);
            return old;
         }
      }
   }

   private void restoreBase(Player p, Attribute attribute, double old) {
      if (attribute != null && !(old < 0.0)) {
         AttributeInstance inst = p.getAttribute(attribute);
         if (inst != null) {
            inst.setBaseValue(old);
         }
      }
   }

   private boolean abilityCurse(Player player) {
      Location eye = player.getEyeLocation();
      World world = player.getWorld();
      RayTraceResult hit = world.rayTraceEntities(eye, eye.getDirection(), 40.0, 1.0, e -> e instanceof LivingEntity && this.isEnemy(player, e));
      if (hit != null && hit.getHitEntity() instanceof LivingEntity target) {
         Location var13 = target.getLocation().add(0.0, 1.0, 0.0);
         RayTraceResult wall = world.rayTraceBlocks(
            eye, var13.toVector().subtract(eye.toVector()).normalize(), eye.distance(var13), FluidCollisionMode.NEVER, true
         );
         if (wall != null) {
            this.msg(player, "Something is in the way", NamedTextColor.RED);
            return false;
         } else {
            eye.clone().add(eye.getDirection().multiply(0.8));
            world.playSound(eye, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 1.0F, 0.8F);
            LivingEntity cursed = target;
            this.curseMarks.put(target.getUniqueId(), new long[]{System.currentTimeMillis() + 1800000L});
            this.curseOwners.put(target.getUniqueId(), player.getUniqueId());
            int curseTicks = this.paramInt(TheringssmppluginMod.Ability.CURSE, "ticks", 3);
            double curseEach = this.param(TheringssmppluginMod.Ability.CURSE, "hearts", 1.5) * 2.0 / curseTicks;

            for (int i = 0; i < curseTicks; i++) {
               this.later(() -> {
                  if (cursed.isValid() && !cursed.isDead() && player.isOnline()) {
                     cursed.setNoDamageTicks(0);
                     RingDamage.hint("CURSE");
                     this.abilityDamage(player, cursed, curseEach);
                     this.emitParticle(cursed.getWorld(), Particle.SOUL, cursed.getLocation().add(0.0, 1.0, 0.0), 8, 0.3, 0.5, 0.3, 0.03);
                  }
               }, i * 10L);
            }

            this.emitParticle(world, Particle.SOUL, var13, 30, 0.4, 0.6, 0.4, 0.05);
            this.dust(var13, TheringssmppluginMod.Ring.HEX.dust, 25, 0.5);
            this.msg(player, "Cursed!", NamedTextColor.DARK_PURPLE);
            return true;
         }
      } else {
         this.msg(player, "Look at an enemy to curse them", NamedTextColor.RED);
         return false;
      }
   }

   private boolean abilityHaunt(final Player player) {
      final UUID id = player.getUniqueId();
      if (!this.haunting.containsKey(id) && player.getGameMode() != GameMode.SPECTATOR) {
         final TheringssmppluginMod.Haunt haunt = new TheringssmppluginMod.Haunt(player.getLocation().clone(), player.getGameMode());
         this.haunting.put(id, haunt);
         player.getPersistentDataContainer().set(this.hauntModeKey(), PersistentDataType.STRING, haunt.previous.name());
         this.emitParticle(player.getWorld(), Particle.SOUL, player.getLocation().add(0.0, 1.0, 0.0), 30, 0.4, 0.8, 0.4, 0.05);
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_AMBIENT, 0.8F, 1.6F);
         player.setGameMode(GameMode.SPECTATOR);
         haunt.task = (new BukkitRunnable() {
               int age = 0;

               public void run() {
                  if (player.isOnline() && !player.isDead() && TheringssmppluginMod.this.haunting.containsKey(id)) {
                     this.age += 2;
                     Location loc = player.getLocation();
                     if (loc.getWorld() != null && loc.getWorld().equals(haunt.origin.getWorld())) {
                        if (loc.distance(haunt.origin) > 10.0) {
                           Vector back = loc.toVector().subtract(haunt.origin.toVector()).normalize().multiply(9.7);
                           Location clamp = haunt.origin.clone().add(back);
                           clamp.setYaw(loc.getYaw());
                           clamp.setPitch(loc.getPitch());
                           player.teleport(clamp);
                        }

                        TheringssmppluginMod.this.emitParticle(
                           player.getWorld(), Particle.SOUL, player.getLocation().add(0.0, 0.5, 0.0), 2, 0.2, 0.3, 0.2, 0.01
                        );
                        if (this.age % 20 == 0) {
                           TheringssmppluginMod.this.msg(
                              player, String.format("Spirit realm - sneak to pop out (%ds)", (200 - this.age) / 20), NamedTextColor.DARK_PURPLE
                           );
                        }

                        if (this.age >= 200) {
                           TheringssmppluginMod.this.endHaunt(player, true);
                        }
                     } else {
                        TheringssmppluginMod.this.endHaunt(player, true);
                     }
                  } else {
                     this.cancel();
                  }
               }
            })
            .runTaskTimer(this, 0L, 2L);
         this.msg(player, "You slip into the spirit realm...", NamedTextColor.DARK_PURPLE);
         return true;
      } else {
         return false;
      }
   }

   private NamespacedKey hauntModeKey() {
      return new NamespacedKey(this, "haunt_gamemode");
   }

   private void restoreStuckHaunt(Player player) {
      String saved = (String)player.getPersistentDataContainer().get(this.hauntModeKey(), PersistentDataType.STRING);
      if (saved != null && !this.haunting.containsKey(player.getUniqueId())) {
         player.getPersistentDataContainer().remove(this.hauntModeKey());

         try {
            player.setGameMode(GameMode.valueOf(saved));
         } catch (IllegalArgumentException var4) {
            player.setGameMode(GameMode.SURVIVAL);
         }
      }
   }

   private void endHaunt(Player player, boolean announce) {
      TheringssmppluginMod.Haunt haunt = this.haunting.remove(player.getUniqueId());
      if (haunt != null) {
         player.getPersistentDataContainer().remove(this.hauntModeKey());
         if (haunt.task != null) {
            haunt.task.cancel();
         }

         Location out = player.getLocation();
         if (out.getWorld() == null || !out.getWorld().equals(haunt.origin.getWorld())) {
            out = haunt.origin.clone();
         } else if (!this.isSafeSpot(out)) {
            Location safe = this.findSafeNear(out, 10);
            out = safe != null ? safe : haunt.origin.clone();
         }

         out.setYaw(player.getLocation().getYaw());
         out.setPitch(player.getLocation().getPitch());
         player.teleport(out);
         player.setGameMode(haunt.previous);
         if (announce) {
            this.emitParticle(player.getWorld(), Particle.SOUL, out.clone().add(0.0, 1.0, 0.0), 30, 0.4, 0.8, 0.4, 0.05);
            player.getWorld().playSound(out, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 0.7F);
            this.msg(player, "You pop out of the spirit realm!", NamedTextColor.DARK_PURPLE);
         }
      }
   }

   @EventHandler
   public void onHauntSneak(PlayerToggleSneakEvent event) {
      TheringssmppluginMod.Haunt haunt = this.haunting.get(event.getPlayer().getUniqueId());
      if (haunt != null && event.isSneaking() && System.currentTimeMillis() - haunt.startedAt > 500L) {
         this.endHaunt(event.getPlayer(), true);
      }
   }

   private int hexMax() {
      return this.paramInt(TheringssmppluginMod.Ability.SPIRIT_REALM, "maxMobs", 3);
   }

   private List<EntityType> storedMobs(Player player) {
      if (this.hexMobsKey == null) {
         this.hexMobsKey = new NamespacedKey(this, "hex_mobs");
      }

      List<EntityType> out = new ArrayList<>();
      String raw = (String)player.getPersistentDataContainer().get(this.hexMobsKey, PersistentDataType.STRING);
      if (raw != null && !raw.isEmpty()) {
         for (String part : raw.split(",")) {
            try {
               out.add(EntityType.valueOf(part));
            } catch (IllegalArgumentException var9) {
            }
         }

         return out;
      } else {
         return out;
      }
   }

   private void saveStoredMobs(Player player, List<EntityType> list) {
      if (this.hexMobsKey == null) {
         this.hexMobsKey = new NamespacedKey(this, "hex_mobs");
      }

      StringBuilder sb = new StringBuilder();

      for (EntityType t : list) {
         sb.append(sb.length() == 0 ? "" : ",").append(t.name());
      }

      player.getPersistentDataContainer().set(this.hexMobsKey, PersistentDataType.STRING, sb.toString());
   }

   private boolean isUndeadType(EntityType type) {
      String n = type.name();
      return n.contains("ZOMBIE")
         || n.contains("SKELETON")
         || n.equals("STRAY")
         || n.equals("HUSK")
         || n.equals("DROWNED")
         || n.equals("PHANTOM")
         || n.equals("ZOGLIN")
         || n.equals("BOGGED")
         || n.contains("WITHER")
         || n.contains("HUSK");
   }

   private boolean isHexSummon(Entity entity) {
      if (this.hexMobTag == null) {
         this.hexMobTag = new NamespacedKey(this, "hex_summon");
      }

      return entity.getPersistentDataContainer().has(this.hexMobTag, PersistentDataType.STRING);
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onHexMobKill(EntityDeathEvent event) {
      LivingEntity dead = event.getEntity();
      if (this.isHexSummon(dead)) {
         event.getDrops().clear();
         event.setDroppedExp(0);
      } else {
         Player killer = dead.getKiller();
         if (killer != null && !(dead instanceof Player) && dead instanceof Mob && this.activeRings(killer).contains(TheringssmppluginMod.Ring.HEX)) {
            EntityType type = dead.getType();
            if (type != EntityType.ENDER_DRAGON && type != EntityType.WITHER && type != EntityType.WARDEN) {
               List<EntityType> list = this.storedMobs(killer);
               int askMode = this.ringParamInt(TheringssmppluginMod.Ring.HEX, "askMode", 1);
               boolean full = list.size() >= this.hexMax();
               if (askMode >= 2 || askMode == 1 && full) {
                  if (!(
                     killer.getOpenInventory().getTopInventory().getHolder() instanceof TheringssmppluginMod.HexMobMenu open
                        && open.pending != null
                        && !open.resolved
                  )) {
                     this.later(() -> {
                        if (killer.isOnline() && !killer.isDead()) {
                           this.openHexMobMenu(killer, type);
                        }
                     }, 5L);
                  }
               } else if (!full) {
                  list.add(type);
                  this.saveStoredMobs(killer, list);
                  this.emitParticle(killer.getWorld(), Particle.SOUL, dead.getLocation().add(0.0, 1.0, 0.0), 20, 0.3, 0.5, 0.3, 0.05);
                  this.msg(
                     killer,
                     "Stored a " + type.name().toLowerCase().replace('_', ' ') + " in your ring (" + list.size() + "/" + this.hexMax() + ")",
                     NamedTextColor.DARK_PURPLE
                  );
               }
            }
         }
      }
   }

   private static String mobName(EntityType type) {
      return type.name().toLowerCase().replace('_', ' ');
   }

   private static Material mobIcon(EntityType type) {
      Material egg = Material.matchMaterial(type.name() + "_SPAWN_EGG");
      return egg != null ? egg : Material.EGG;
   }

   private boolean cmdSpiritMobs(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         if (!this.ownsRing(player, TheringssmppluginMod.Ring.HEX)) {
            player.sendMessage(Component.text("You need a Hex Ring.", NamedTextColor.RED));
            return true;
         } else {
            this.openHexMobMenu(player, null);
            return true;
         }
      } else {
         sender.sendMessage(Component.text("Only players can use this.", NamedTextColor.RED));
         return true;
      }
   }

   private void openHexMobMenu(Player player, EntityType pending) {
      TheringssmppluginMod.HexMobMenu menu = new TheringssmppluginMod.HexMobMenu();
      menu.pending = pending;
      menu.inventory = Bukkit.createInventory(menu, 36, Component.text(pending == null ? "Stored spirits" : "Store this mob?", NamedTextColor.DARK_PURPLE));
      this.renderHexMobMenu(player, menu);
      player.openInventory(menu.inventory);
   }

   private void renderHexMobMenu(Player player, TheringssmppluginMod.HexMobMenu menu) {
      Inventory inv = menu.inventory;
      inv.clear();
      List<EntityType> stored = this.storedMobs(player);
      int max = this.hexMax();
      boolean full = stored.size() >= max;
      if (menu.pending != null) {
         inv.setItem(
            4,
            full
               ? this.icon(
                  mobIcon(menu.pending),
                  "New: " + mobName(menu.pending),
                  NamedTextColor.LIGHT_PURPLE,
                  true,
                  "Your ring is full (" + stored.size() + "/" + max + ")",
                  "Click one of your stored mobs below to replace it"
               )
               : this.icon(
                  mobIcon(menu.pending),
                  "New: " + mobName(menu.pending),
                  NamedTextColor.LIGHT_PURPLE,
                  true,
                  "Click to store it (" + stored.size() + "/" + max + ")"
               )
         );
      }

      for (int i = 0; i < max && i < 18; i++) {
         if (i < stored.size()) {
            EntityType type = stored.get(i);
            inv.setItem(
               9 + i,
               menu.pending == null
                  ? this.icon(mobIcon(type), mobName(type), NamedTextColor.DARK_PURPLE, false, "Click to drop this mob")
                  : (
                     full
                        ? this.icon(
                           mobIcon(type), mobName(type), NamedTextColor.DARK_PURPLE, false, "Click to replace it with the new " + mobName(menu.pending)
                        )
                        : this.icon(mobIcon(type), mobName(type), NamedTextColor.DARK_PURPLE, false, "Stored")
                  )
            );
         } else {
            inv.setItem(9 + i, this.icon(Material.LIGHT_GRAY_STAINED_GLASS_PANE, "Empty slot", NamedTextColor.GRAY, false, "Kill a mob to store it"));
         }
      }

      inv.setItem(
         31,
         this.icon(
            Material.BARRIER,
            menu.pending != null ? "Don't store it" : "Close",
            NamedTextColor.RED,
            false,
            menu.pending != null ? "Let the mob go" : "Stored mobs: " + stored.size() + "/" + max
         )
      );
   }

   @EventHandler
   public void onHexMobMenuClick(InventoryClickEvent event) {
      if (event.getInventory().getHolder() instanceof TheringssmppluginMod.HexMobMenu menu) {
         event.setCancelled(true);
         if (event.getWhoClicked() instanceof Player player && event.getClickedInventory() == event.getInventory()) {
            int slot = event.getSlot();
            List<EntityType> stored = this.storedMobs(player);
            int max = this.hexMax();
            if (slot == 31) {
               menu.resolved = true;
               if (menu.pending != null) {
                  this.msg(player, "You let the " + mobName(menu.pending) + " go", NamedTextColor.GRAY);
               }

               this.later(player::closeInventory, 1L);
            } else if (menu.pending != null && slot == 4) {
               if (stored.size() < max) {
                  stored.add(menu.pending);
                  this.saveStoredMobs(player, stored);
                  menu.resolved = true;
                  this.msg(player, "Stored a " + mobName(menu.pending) + " in your ring (" + stored.size() + "/" + max + ")", NamedTextColor.DARK_PURPLE);
                  this.later(player::closeInventory, 1L);
               } else {
                  this.msg(player, "Your ring is full: click one of your stored mobs to replace it", NamedTextColor.RED);
               }
            } else {
               int index = slot - 9;
               if (index >= 0 && index < stored.size()) {
                  EntityType old = stored.get(index);
                  if (menu.pending == null) {
                     stored.remove(index);
                     this.saveStoredMobs(player, stored);
                     this.msg(player, "Dropped the " + mobName(old) + " (" + stored.size() + "/" + max + ")", NamedTextColor.DARK_PURPLE);
                     player.playSound(player.getLocation(), Sound.ENTITY_ALLAY_ITEM_TAKEN, 0.8F, 0.8F);
                     this.renderHexMobMenu(player, menu);
                  } else if (stored.size() >= max) {
                     stored.set(index, menu.pending);
                     this.saveStoredMobs(player, stored);
                     menu.resolved = true;
                     this.msg(player, "Replaced the " + mobName(old) + " with a " + mobName(menu.pending), NamedTextColor.DARK_PURPLE);
                     this.later(player::closeInventory, 1L);
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onHexMobMenuDrag(InventoryDragEvent event) {
      if (event.getInventory().getHolder() instanceof TheringssmppluginMod.HexMobMenu) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onHexMobMenuClose(InventoryCloseEvent event) {
      if (event.getInventory().getHolder() instanceof TheringssmppluginMod.HexMobMenu menu && menu.pending != null && !menu.resolved) {
         menu.resolved = true;
         if (event.getPlayer() instanceof Player player) {
            this.msg(player, "You let the " + mobName(menu.pending) + " go", NamedTextColor.GRAY);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onHexMobTarget(EntityTargetLivingEntityEvent event) {
      if (this.isHexSummon(event.getEntity())) {
         String ownerRaw = (String)event.getEntity().getPersistentDataContainer().get(this.hexMobTag, PersistentDataType.STRING);
         Player owner = ownerRaw == null ? null : Bukkit.getPlayer(UUID.fromString(ownerRaw));
         LivingEntity target = event.getTarget();
         if (target != null) {
            if (owner == null
               || !(target instanceof Player)
               || (target.equals(owner) ? !this.hexTurned.contains(event.getEntity().getUniqueId()) : !this.isEnemy(owner, target))) {
               event.setCancelled(true);
            }
         }
      }
   }

   private boolean abilitySpiritRealm(Player player) {
      UUID id = player.getUniqueId();
      List<EntityType> stored = this.storedMobs(player);
      if (stored.isEmpty()) {
         this.msg(player, "You have no stored mobs. Kill mobs to store them (up to " + this.hexMax() + ")", NamedTextColor.RED);
         return false;
      } else if (!this.hexRunning.add(id)) {
         this.msg(player, "Your spirits are already out", NamedTextColor.RED);
         return false;
      } else {
         if (this.hexMobTag == null) {
            this.hexMobTag = new NamespacedKey(this, "hex_summon");
         }

         World world = player.getWorld();
         List<Mob> mobs = new ArrayList<>();

         for (EntityType type : stored) {
            Location at = player.getLocation().add(RANDOM.nextDouble() * 4.0 - 2.0, 0.5, RANDOM.nextDouble() * 4.0 - 2.0);

            try {
               Entity spawned = world.spawnEntity(at, type);
               if (spawned instanceof Mob mob) {
                  mob.setPersistent(false);
                  mob.setRemoveWhenFarAway(true);
                  mob.setCanPickupItems(false);
                  mob.getPersistentDataContainer().set(this.hexMobTag, PersistentDataType.STRING, id.toString());
                  mob.customName(Component.text(player.getName() + "'s spirit", NamedTextColor.DARK_PURPLE));
                  mobs.add(mob);
                  this.emitParticle(world, Particle.SOUL, at.clone().add(0.0, 1.0, 0.0), 20, 0.3, 0.5, 0.3, 0.05);
               } else if (spawned != null) {
                  spawned.remove();
               }
            } catch (Exception var11) {
            }
         }

         if (mobs.isEmpty()) {
            this.hexRunning.remove(id);
            this.msg(player, "The spirits would not come", NamedTextColor.RED);
            return false;
         } else {
            world.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 1.2F, 0.6F);
            Title title = Title.title(
               Component.text("SPIRIT REALM", NamedTextColor.DARK_PURPLE, new TextDecoration[]{TextDecoration.BOLD}),
               Component.text("Your spirits are loose", NamedTextColor.GRAY)
            );
            player.showTitle(title);
            Map<UUID, Integer> lastAttack = new HashMap<>();
            this.timed(5, 400, age -> {
               boolean over = !player.isOnline() || player.isDead() || age + 5 >= 400;
               if (over) {
                  for (Mob mobx : mobs) {
                     this.hexTurned.remove(mobx.getUniqueId());
                     if (mobx.isValid()) {
                        Location loc = mobx.getLocation().add(0.0, 1.0, 0.0);
                        if (player.isOnline()) {
                           this.dustLine(loc, player.getLocation().add(0.0, 1.0, 0.0), TheringssmppluginMod.Ring.HEX.dust);
                        }

                        this.emitParticle(world, Particle.SOUL, loc, 15, 0.3, 0.5, 0.3, 0.05);
                        mobx.remove();
                     }
                  }

                  this.hexRunning.remove(id);
                  if (player.isOnline()) {
                     this.msg(player, "Your spirits return to the ring", NamedTextColor.DARK_PURPLE);
                  }

                  return false;
               } else {
                  for (Mob mobx : mobs) {
                     if (mobx.isValid() && !mobx.isDead()) {
                        UUID mobId = mobx.getUniqueId();
                        if (age % 20 == 0 && !this.isUndeadType(mobx.getType())) {
                           if (RANDOM.nextDouble() * 100.0 < this.param(TheringssmppluginMod.Ability.SPIRIT_REALM, "turnChance", 20.0)) {
                              this.hexTurned.add(mobId);
                           } else {
                              this.hexTurned.remove(mobId);
                           }
                        }

                        LivingEntity target = null;
                        if (this.hexTurned.contains(mobId)) {
                           target = player;
                        } else {
                           double best = 1600.0;

                           for (Player candidate : world.getPlayers()) {
                              if (this.isEnemy(player, candidate)) {
                                 double d = candidate.getLocation().distanceSquared(mobx.getLocation());
                                 if (d < best) {
                                    best = d;
                                    target = candidate;
                                 }
                              }
                           }
                        }

                        if (target == null) {
                           mobx.setTarget(null);
                           if (mobx.getLocation().distanceSquared(player.getLocation()) > 36.0) {
                              mobx.getPathfinder().moveTo(player.getLocation());
                           }
                        } else {
                           mobx.setTarget(target);
                           mobx.getPathfinder().moveTo(target.getLocation());
                           if (mobx.getLocation().distanceSquared(target.getLocation()) < 12.25 && age - lastAttack.getOrDefault(mobId, -100) >= 20) {
                              lastAttack.put(mobId, age);
                              double dmg = 3.0;
                              AttributeInstance atk = mobx.getAttribute(Attribute.ATTACK_DAMAGE);
                              if (atk != null && atk.getValue() > 0.0) {
                                 dmg = Math.min(8.0, atk.getValue());
                              }

                              target.damage(this.currentAbility == null ? dmg : dmg * this.damageMult(this.currentAbility), mobx);
                              this.emitParticle(world, Particle.SOUL, target.getLocation().add(0.0, 1.0, 0.0), 6, 0.3, 0.4, 0.3, 0.03);
                           }
                        }
                     }
                  }

                  if (age % 20 == 0) {
                     for (Mob mobxx : mobs) {
                        if (mobxx.isValid()) {
                           this.emitParticle(world, Particle.SOUL, mobxx.getLocation().add(0.0, 1.0, 0.0), 3, 0.3, 0.5, 0.3, 0.01);
                        }
                     }
                  }

                  return true;
               }
            });
            this.msg(player, "Spirit Realm! Your stored mobs are loose for 20s", NamedTextColor.DARK_PURPLE);
            return true;
         }
      }
   }

   private boolean heldInPlace(Player player) {
      UUID id = player.getUniqueId();
      long now = System.currentTimeMillis();
      if (!this.frozen.containsKey(id) && !this.lockdownHeld.contains(id)) {
         for (TheringssmppluginMod.Realm realm : this.realms.values()) {
            if (realm.trapped.contains(id)) {
               return true;
            }
         }

         for (Map<UUID, Long> held : this.whirlpoolHeld.values()) {
            Long until = held.get(id);
            if (until != null && until >= now) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onHeldDeath(PlayerDeathEvent event) {
      Player dead = event.getPlayer();
      this.releaseFrozen(dead.getUniqueId());
      this.lockdownHeld.remove(dead.getUniqueId());
      this.floatyRespawn.remove(dead.getUniqueId());
      dead.setGravity(true);
   }

   @EventHandler
   public void onFloatyRespawn(PlayerRespawnEvent event) {
      Player player = event.getPlayer();
      this.floatyRespawn.remove(player.getUniqueId());
      player.setGravity(true);
      this.later(() -> {
         if (player.isOnline()) {
            player.setGravity(true);
            player.removePotionEffect(PotionEffectType.SLOW_FALLING);
            PotionEffect jump = player.getPotionEffect(PotionEffectType.JUMP_BOOST);
            if (jump != null && jump.getAmplifier() >= 100) {
               player.removePotionEffect(PotionEffectType.JUMP_BOOST);
            }

            PotionEffect slow = player.getPotionEffect(PotionEffectType.SLOWNESS);
            if (slow != null && slow.getAmplifier() >= 2) {
               player.removePotionEffect(PotionEffectType.SLOWNESS);
            }
         }
      }, 1L);
   }

   private void endRealm(UUID caster) {
      TheringssmppluginMod.Realm realm = this.realms.remove(caster);
      if (realm != null) {
         for (BlockDisplay panel : realm.displays) {
            panel.remove();
         }

         realm.displays.clear();
      }
   }

   private BlockDisplay voidPanel(Location at, Vector normal, float size) {
      Quaternionf rotation = new Quaternionf()
         .rotationTo(new Vector3f(0.0F, 0.0F, 1.0F), new Vector3f((float)normal.getX(), (float)normal.getY(), (float)normal.getZ()));
      Vector3f half = new Vector3f(size / 2.0F, size / 2.0F, 0.1F);
      rotation.transform(half);
      Vector3f translation = half.negate();
      Location spawnAt = at.clone();
      spawnAt.setYaw(0.0F);
      spawnAt.setPitch(0.0F);
      return (BlockDisplay)at.getWorld().spawn(spawnAt, BlockDisplay.class, e -> {
         e.setBlock(Material.BLACK_CONCRETE.createBlockData());
         e.setBrightness(new Brightness(0, 0));
         e.setPersistent(false);
         e.setViewRange(3.0F);
         e.setTransformation(new Transformation(translation, rotation, new Vector3f(size, size, 0.2F), new Quaternionf()));
      });
   }

   private void buildVoid(TheringssmppluginMod.Realm realm, Location center, double radius) {
      double shellRadius = radius + 1.5;
      int count = 250;
      double golden = Math.PI * (3.0 - Math.sqrt(5.0));

      for (int i = 0; i < count; i++) {
         double y = 1.0 - 2.0 * (i + 0.5) / count;
         double ring = Math.sqrt(1.0 - y * y);
         double theta = golden * i;
         Vector normal = new Vector(Math.cos(theta) * ring, y, Math.sin(theta) * ring);
         realm.displays.add(this.voidPanel(center.clone().add(normal.clone().multiply(shellRadius)), normal, 3.6F));
      }
   }

   private boolean abilityWhirlpool(Player player) {
      World world = player.getWorld();
      world.playSound(player.getLocation(), Sound.ENTITY_GENERIC_SPLASH, 1.5F, 0.6F);
      this.timed(1, 120, age -> {
         if (player.isOnline() && !player.isDead()) {
            Location center = player.getLocation();

            for (int arm = 0; arm < 3; arm++) {
               for (int k = 1; k <= 6; k++) {
                  double r = this.param(TheringssmppluginMod.Ability.WHIRLPOOL, "radius", 5.0) * k / 6.0;
                  double a = age * 0.35 + arm * 2.094 - k * 0.5;
                  Location p = center.clone().add(Math.cos(a) * r, 0.3, Math.sin(a) * r);
                  this.emitParticle(world, Particle.SPLASH, p, 3, 0.15, 0.1, 0.15, 0.0);
                  this.dust(p, TheringssmppluginMod.Ring.TIDE.dust, 1, 0.1);
               }
            }

            if (age % 6 == 0) {
               this.emitParticle(world, Particle.BUBBLE_POP, center.clone().add(0.0, 0.5, 0.0), 12, 2.5, 0.3, 2.5, 0.0);
            }

            if (age % 20 == 0) {
               world.playSound(center, Sound.BLOCK_WATER_AMBIENT, 1.2F, 0.6F);
            }

            Map<UUID, Long> held = this.whirlpoolHeld.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>());
            long now = System.currentTimeMillis();
            held.values().removeIf(until -> until < now);

            for (LivingEntity target : this.enemiesNear(player, center, this.param(TheringssmppluginMod.Ability.WHIRLPOOL, "radius", 5.0))) {
               held.put(target.getUniqueId(), now + 500L);
               Vector rel = target.getLocation().toVector().subtract(center.toVector());
               double horizontal = Math.hypot(rel.getX(), rel.getZ());
               Vector spin = new Vector(-rel.getZ(), 0.0, rel.getX());
               spin = spin.lengthSquared() < 0.01 ? new Vector(1, 0, 0) : spin.normalize();
               spin.multiply(0.4);
               Vector pull = new Vector(-rel.getX(), 0.0, -rel.getZ());
               if (horizontal > 1.2 && pull.lengthSquared() > 0.01) {
                  pull.normalize().multiply(0.2);
               } else {
                  pull.multiply(0);
               }

               double lift = Math.max(-0.1, Math.min(0.2, (center.getY() - target.getLocation().getY()) * 0.1));
               target.setVelocity(spin.add(pull).setY(lift));
               if (age % 10 == 0) {
                  target.setNoDamageTicks(0);
                  RingDamage.hint("WHIRLPOOL");
                  this.abilityDamage(player, target, 1.0);
                  this.emitParticle(world, Particle.SPLASH, target.getLocation().add(0.0, 1.0, 0.0), 10, 0.3, 0.5, 0.3, 0.0);
               }
            }

            return true;
         } else {
            return false;
         }
      });
      this.msg(player, "Whirlpool!", NamedTextColor.DARK_AQUA);
      return true;
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onWhirlpoolAttack(EntityDamageByEntityEvent event) {
      if (event.getEntity() instanceof Player victim) {
         Map<UUID, Long> held = this.whirlpoolHeld.get(victim.getUniqueId());
         if (held != null && !held.isEmpty()) {
            Entity attacker = event.getDamager();
            if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter) {
               attacker = shooter;
            }

            Long until = held.get(attacker.getUniqueId());
            if (until != null && until >= System.currentTimeMillis()) {
               event.setCancelled(true);
               this.emitParticle(victim.getWorld(), Particle.SPLASH, attacker.getLocation().add(0.0, 1.0, 0.0), 6, 0.3, 0.4, 0.3, 0.0);
            }
         }
      }
   }

   private boolean abilityBubbleShield(Player player) {
      UUID id = player.getUniqueId();
      int bubbleTicks = (int)Math.round(this.param(TheringssmppluginMod.Ability.BUBBLE_SHIELD, "seconds", 8.0) * 20.0);
      long until = System.currentTimeMillis() + bubbleTicks * 50L;
      this.bubbleUntil.put(id, until);
      this.bubblePool.put(id, 0.0);
      this.bubbleHits.put(id, 0);
      this.bubbleFullHits.put(id, 0);
      World world = player.getWorld();
      world.playSound(player.getLocation(), Sound.ENTITY_GENERIC_SPLASH, 1.2F, 1.3F);
      this.timed(2, bubbleTicks, age -> {
         Long current = this.bubbleUntil.get(id);
         if (player.isOnline() && current != null && current == until) {
            Location center = player.getLocation().add(0.0, 1.0, 0.0);

            for (int i = 0; i < 24; i++) {
               Vector v = new Vector(RANDOM.nextGaussian(), RANDOM.nextGaussian(), RANDOM.nextGaussian());
               if (!(v.lengthSquared() < 1.0E-4)) {
                  v.normalize().multiply(1.9);
                  this.dust(center.clone().add(v), TheringssmppluginMod.Ring.TIDE.dust, 1, 0.02);
               }
            }

            if (age % 6 == 0) {
               this.emitParticle(world, Particle.BUBBLE_POP, center, 6, 1.0, 1.0, 1.0, 0.0);
            }

            return true;
         } else {
            return false;
         }
      });
      this.later(() -> {
         Long current = this.bubbleUntil.get(id);
         if (current != null && current == until) {
            this.popBubble(player);
         }
      }, bubbleTicks + 2L);
      this.msg(player, "Bubble Shield!", NamedTextColor.DARK_AQUA);
      return true;
   }

   private void popBubble(Player player) {
      UUID id = player.getUniqueId();
      this.bubbleUntil.remove(id);
      this.bubblePool.remove(id);
      this.bubbleHits.remove(id);
      this.bubbleFullHits.remove(id);
      this.bubbleHits.remove(id);
      this.bubbleFullHits.remove(id);
      if (player.isOnline()) {
         Location center = player.getLocation().add(0.0, 1.0, 0.0);
         this.emitParticle(player.getWorld(), Particle.SPLASH, center, 40, 1.0, 1.0, 1.0, 0.0);
         this.emitParticle(player.getWorld(), Particle.BUBBLE_POP, center, 30, 1.0, 1.0, 1.0, 0.0);
         player.getWorld().playSound(center, Sound.ENTITY_GENERIC_SPLASH, 1.2F, 0.8F);
         this.msg(player, "Your bubble popped", NamedTextColor.GRAY);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBubbleDamage(EntityDamageEvent event) {
      if (event.getEntity() instanceof Player player) {
         Long until = this.bubbleUntil.get(player.getUniqueId());
         if (until != null && until > System.currentTimeMillis()) {
            DamageCause cause = event.getCause();
            if (cause != DamageCause.VOID && cause != DamageCause.KILL && cause != DamageCause.SUICIDE) {
               double damage = event.getFinalDamage();
               if (!(damage <= 0.0)) {
                  UUID bid = player.getUniqueId();
                  event.setCancelled(true);
                  int hits = this.bubbleHits.merge(bid, 1, Integer::sum);
                  int fullHits = this.bubbleFullHits.getOrDefault(bid, 0);
                  if (damage >= 6.0) {
                     this.bubbleFullHits.put(bid, ++fullHits);
                  }

                  this.emitParticle(player.getWorld(), Particle.BUBBLE_POP, player.getLocation().add(0.0, 1.0, 0.0), 10, 0.8, 0.8, 0.8, 0.0);
                  player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BUBBLE_COLUMN_BUBBLE_POP, 1.0F, 1.0F);
                  if (hits >= this.paramInt(TheringssmppluginMod.Ability.BUBBLE_SHIELD, "maxHits", 7)
                     || fullHits >= this.paramInt(TheringssmppluginMod.Ability.BUBBLE_SHIELD, "maxFullHits", 5)) {
                     this.popBubble(player);
                  }
               }
            }
         }
      }
   }

   private BlockDisplay effectCube(Location at, BlockData data, Quaternionf rot, float size, int teleportTicks) {
      Location spawnAt = at.clone();
      spawnAt.setYaw(0.0F);
      spawnAt.setPitch(0.0F);
      Vector3f translation = new Vector3f(-size / 2.0F, 0.5F - size / 2.0F, -size / 2.0F);
      rot.transform(translation);
      BlockDisplay cube = (BlockDisplay)at.getWorld().spawn(spawnAt, BlockDisplay.class, e -> {
         e.setBlock(data);
         e.setPersistent(false);
         e.setTeleportDuration(teleportTicks);
         e.setTransformation(new Transformation(translation, new Quaternionf(rot), new Vector3f(size, size, size), new Quaternionf()));
      });
      this.effectEntities.add(cube);
      return cube;
   }

   private void shrinkAndRemove(BlockDisplay cube, Quaternionf rot, int ticks) {
      if (cube.isValid()) {
         float size = 0.01F;
         Vector3f translation = new Vector3f(-size / 2.0F, 0.5F - size / 2.0F, -size / 2.0F);
         rot.transform(translation);
         cube.setInterpolationDelay(0);
         cube.setInterpolationDuration(ticks);
         cube.setTransformation(new Transformation(translation, new Quaternionf(rot), new Vector3f(size, size, size), new Quaternionf()));
      }

      this.later(() -> {
         cube.remove();
         this.effectEntities.remove(cube);
      }, ticks + 2L);
   }

   private void setWaveWater(Block block, int level) {
      Levelled water = (Levelled)Material.WATER.createBlockData();
      water.setLevel(level);
      block.setBlockData(water, false);
   }

   private void restoreWaveWater(Block block) {
      BlockData original = this.waveWater.remove(block);
      if (original != null && (block.getType() == Material.WATER || block.getType().isAir())) {
         block.setBlockData(original, false);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onWaveWaterFlow(BlockFromToEvent event) {
      if (!this.waveWater.isEmpty() && (this.waveWater.containsKey(event.getBlock()) || this.waveWater.containsKey(event.getToBlock()))) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onWaveWaterLevel(FluidLevelChangeEvent event) {
      if (!this.waveWater.isEmpty() && this.waveWater.containsKey(event.getBlock())) {
         event.setCancelled(true);
      }
   }

   private double waveColumnScale(double var1, int var3, double var4, int var6) {
      return SurfTune.columnScale(var1, var3, var4, var6);
   }

   private int waveHeight(double columnScale) {
      return Math.max(1, (int)Math.round(8.0 * columnScale));
   }

   private List<int[]> waveColumn(int var1) {
      return SurfTune.column(var1);
   }

   private int tideLevel(Player player) {
      int best = 0;

      for (ItemStack item : this.ringItems(player)) {
         if (this.ringOf(item) == TheringssmppluginMod.Ring.TIDE) {
            best = Math.max(best, this.levelOf(TheringssmppluginMod.Ring.TIDE, item));
         }
      }

      return best;
   }

   private boolean abilityTsunami(final Player player) {
      SurfTune.refresh(this.getConfig());
      final World world = player.getWorld();
      Vector flat = player.getEyeLocation().getDirection().setY(0);
      if (flat.lengthSquared() < 0.01) {
         flat = new Vector(0, 0, 1);
      }

      final Vector fwd = flat.normalize();
      final Vector side = new Vector(-fwd.getZ(), 0.0, fwd.getX());
      final Location pos = player.getLocation().add(fwd.clone().multiply(2));
      final Set<UUID> hit = new HashSet<>();
      int half = 5;
      final double startX = pos.getX();
      final double startZ = pos.getZ();
      final TheringssmppluginMod.SurfRide ride = this.surfToggled(player) ? this.startSurf(player, fwd) : null;
      final Map<Block, Integer> wave = new HashMap<>();
      final Map<Block, Integer> levels = new HashMap<>();
      final boolean[] moving = new boolean[]{true};
      final boolean[] hitWall = new boolean[]{false};
      int tideLevel = this.tideLevel(player);
      final double dm = this.durMult(TheringssmppluginMod.Ability.TSUNAMI);
      final int[] fallStart = new int[]{(int)Math.round((36 + 20 * tideLevel) * dm)};
      final int[] fallTicks = new int[]{Math.max(8, (int)Math.round(20.0 * dm))};
      final boolean[] rangeEnded = new boolean[]{false};
      final double maxRange = (ride != null ? 20.0 : 15.0) * dm;
      world.playSound(pos, Sound.ENTITY_GENERIC_SPLASH, 2.0F, 0.5F);
      world.playSound(pos, Sound.ENTITY_DOLPHIN_SPLASH, 2.0F, 0.5F);
      (new BukkitRunnable() {
            int age = 0;

            private void fill(Block block, int level) {
               Integer current = levels.get(block);
               if (current == null || current != level) {
                  TheringssmppluginMod.this.setWaveWater(block, level);
                  levels.put(block, level);
               }
            }

            public void run() {
               TheringssmppluginMod.Ability prev = TheringssmppluginMod.this.currentAbility;
               TheringssmppluginMod.this.currentAbility = TheringssmppluginMod.Ability.TSUNAMI;

               try {
                  this.runBody();
               } finally {
                  TheringssmppluginMod.this.currentAbility = prev;
               }
            }

            private void runBody() {
               SurfTune.steerWave(player, fwd, side, ride, hitWall);
               if (!player.isOnline()) {
                  moving[0] = false;
               }

               int fa = this.age - fallStart[0];
               if (moving[0] && fa >= fallTicks[0]) {
                  moving[0] = false;
               }

               if (!moving[0] && ride != null && ride.active) {
                  TheringssmppluginMod.this.endSurf(player, false);
               }

               if (moving[0]) {
                  double fall = fa <= 0 ? 1.0 : Math.max(0.0, 1.0 - (double)fa / fallTicks[0]);
                  double grow = Math.min(1.0, (this.age + 2) / 14.0);
                  double scale = grow * Math.max(0.1, fall);
                  double speed = 0.8 * (0.35 + 0.65 * fall) * (rangeEnded[0] ? fall : 1.0);
                  Block ahead = pos.clone().add(fwd.clone().multiply(5)).getBlock();
                  if (!hitWall[0] && !ahead.getRelative(BlockFace.UP).isPassable() && !ahead.getRelative(BlockFace.UP, 2).isPassable()) {
                     hitWall[0] = true;
                     fallStart[0] = Math.min(fallStart[0], this.age);
                     TheringssmppluginMod.this.emitParticle(
                        world, Particle.SPLASH, pos.clone().add(fwd.clone().multiply(4)).add(0.0, 2.0, 0.0), 120, 4.0, 2.0, 1.0, 0.0
                     );
                     world.playSound(pos, Sound.ENTITY_GENERIC_SPLASH, 2.0F, 0.7F);
                  }

                  if (!hitWall[0] && !rangeEnded[0] && SurfTune.reach(pos.getX() - startX, pos.getZ() - startZ, ride) >= maxRange) {
                     rangeEnded[0] = true;
                     fallStart[0] = Math.min(fallStart[0], this.age);
                     fallTicks[0] = Math.max(fallTicks[0], (int)Math.round(60.0 * dm));
                  }

                  if (!hitWall[0]) {
                     pos.add(fwd.clone().multiply(speed));
                  }

                  if (this.age % 2 == 0) {
                     pos.setY(TheringssmppluginMod.this.groundAt(pos).getY());
                  }

                  if (this.age % 2 == 0) {
                     Map<Block, Integer> cells = new HashMap<>();

                     for (int i = -5; i <= 5; i++) {
                        Location column = pos.clone().add(side.clone().multiply(i)).add(SurfTune.bow(fwd, i));
                        int baseY = (int)Math.floor(TheringssmppluginMod.this.groundAt(column).getY());
                        int height = TheringssmppluginMod.this.waveHeight(TheringssmppluginMod.this.waveColumnScale((double)i, this.age, scale, 5));

                        for (int[] c : TheringssmppluginMod.this.waveColumn(height)) {
                           Location at = column.clone().add(fwd.clone().multiply(c[0]));
                           cells.put(world.getBlockAt(at.getBlockX(), baseY + c[1], at.getBlockZ()), c[2]);
                        }
                     }

                     SurfTune.fillGaps(cells, fwd);
                     SurfTune.foam(world, pos, fwd, side, this.age, scale, TheringssmppluginMod.this.particleIntensity);

                     for (Entry<Block, Integer> cell : cells.entrySet()) {
                        Block block = cell.getKey();
                        Integer stage = wave.get(block);
                        if (stage != null) {
                           wave.put(block, -1);
                           this.fill(block, cell.getValue());
                        } else if (!block.isLiquid() && (block.getType().isAir() || block.isReplaceable()) && !(block.getState(false) instanceof TileState)) {
                           TheringssmppluginMod.this.waveWater.put(block, block.getBlockData());
                           this.fill(block, cell.getValue());
                           wave.put(block, -1);
                        }
                     }

                     for (Entry<Block, Integer> entry : wave.entrySet()) {
                        if (entry.getValue() < 0 && !cells.containsKey(entry.getKey())) {
                           entry.setValue(0);
                        }
                     }
                  }

                  if (ride != null && ride.active) {
                     TheringssmppluginMod.this.surfTick(ride, player, pos, fwd, side, 5, scale, speed, this.age);
                  }

                  for (int i = -5; i <= 5; i++) {
                     int height = TheringssmppluginMod.this.waveHeight(TheringssmppluginMod.this.waveColumnScale((double)i, this.age, scale, 5));
                     Location column = pos.clone().add(side.clone().multiply(i));
                     Location top = column.clone().add(fwd.clone().multiply(1.5)).add(0.0, height + 0.3, 0.0);
                     TheringssmppluginMod.this.emitParticle(world, Particle.SPLASH, top, 3, 0.35, 0.25, 0.35, 0.0);
                     if (height >= 5) {
                        TheringssmppluginMod.this.emitParticle(
                           world, Particle.CLOUD, column.clone().add(fwd.clone().multiply(5)).add(0.0, height - 0.5, 0.0), 1, 0.2, 0.1, 0.2, 0.01
                        );
                     }

                     if (this.age % 2 == 0) {
                        TheringssmppluginMod.this.emitParticle(
                           world,
                           Particle.BUBBLE_POP,
                           column.clone().add(fwd.clone().multiply(1.0)).add(0.0, height / 2.0, 0.0),
                           2,
                           0.5,
                           height / 3.0,
                           0.5,
                           0.0
                        );
                     }
                  }

                  if (this.age % 8 == 0) {
                     world.playSound(pos, Sound.BLOCK_WATER_AMBIENT, 2.0F, 0.5F);
                  }

                  if (scale >= 0.3) {
                     for (LivingEntity target : world.getNearbyLivingEntities(pos.clone().add(0.0, 4.0, 0.0), 9.5, 7.0, 9.5)) {
                        if (TheringssmppluginMod.this.isEnemy(player, target)) {
                           Vector rel = target.getLocation().toVector().subtract(pos.toVector());
                           double along = rel.dot(fwd);
                           if (!(along > 5.5)
                              && !(along < -3.5)
                              && !(Math.abs(rel.dot(side)) > 5.5)
                              && !(rel.getY() > 2.0 + 8.0 * scale)
                              && !(rel.getY() < -2.0)) {
                              TheringssmppluginMod.this.windSafeUntil.put(target.getUniqueId(), System.currentTimeMillis() + 4000L);
                              if (hit.add(target.getUniqueId())) {
                                 TheringssmppluginMod var10000 = TheringssmppluginMod.this;
                                 Player var10001 = player;
                                 RingDamage.hint("TSUNAMI");
                                 var10000.abilityDamage(var10001, target, 12.0);
                                 TheringssmppluginMod.this.emitParticle(world, Particle.SPLASH, target.getLocation().add(0.0, 1.0, 0.0), 40, 0.5, 0.8, 0.5, 0.0);
                                 world.playSound(target.getLocation(), Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1.5F, 0.8F);
                              }

                              if (target.isValid() && !target.isDead()) {
                                 target.setVelocity(fwd.clone().multiply(speed).setY(0.15));
                              }
                           }
                        }
                     }
                  }
               }

               Iterator<Entry<Block, Integer>> it = wave.entrySet().iterator();

               while (it.hasNext()) {
                  Entry<Block, Integer> entryx = it.next();
                  int stage = entryx.getValue();
                  if (stage < 0) {
                     if (!moving[0]) {
                        entryx.setValue(0);
                     }
                  } else {
                     entryx.setValue(++stage);
                     Block block = entryx.getKey();
                     if (stage == 2) {
                        this.fill(block, 3);
                     } else if (stage == 4) {
                        this.fill(block, 5);
                     } else if (stage == 6) {
                        this.fill(block, 7);
                     } else if (stage >= 8) {
                        TheringssmppluginMod.this.restoreWaveWater(block);
                        levels.remove(block);
                        it.remove();
                     }
                  }
               }

               if (!moving[0] && wave.isEmpty()) {
                  this.cancel();
               }

               this.age++;
            }

            public synchronized void cancel() throws IllegalStateException {
               if (ride != null && ride.active) {
                  TheringssmppluginMod.this.endSurf(player, false);
               }

               for (Block block : new ArrayList<>(wave.keySet())) {
                  TheringssmppluginMod.this.restoreWaveWater(block);
               }

               wave.clear();
               levels.clear();
               super.cancel();
            }
         })
         .runTaskTimer(this, 0L, 1L);
      this.msg(player, tideLevel > 0 ? "Tsunami! (+" + tideLevel + "s)" : "Tsunami!", NamedTextColor.DARK_AQUA);
      return true;
   }

   private boolean ownsTide(Player player) {
      EnumSet<TheringssmppluginMod.Ring> owned = this.ownedCache.get(player.getUniqueId());
      return owned != null && owned.contains(TheringssmppluginMod.Ring.TIDE);
   }

   private boolean surfToggled(Player player) {
      if (!this.getConfig().getBoolean("features.surfing", true)) {
         return false;
      } else {
         Byte value = (Byte)player.getPersistentDataContainer().get(this.surfKey, PersistentDataType.BYTE);
         return value != null && value == 1;
      }
   }

   private boolean cmdSurfToggle(CommandSender sender, String[] args) {
      if (SurfTune.handles(args)) {
         if (SurfTune.command(this.getConfig(), sender, args)) {
            this.saveConfig();
         }

         return true;
      } else if (sender instanceof Player player) {
         if (!this.refreshRings(player).contains(TheringssmppluginMod.Ring.TIDE)) {
            this.msg(player, "You need a Tide Ring.", NamedTextColor.RED);
            return true;
         } else {
            boolean on = !this.surfToggled(player);
            player.getPersistentDataContainer().set(this.surfKey, PersistentDataType.BYTE, (byte)(on ? 1 : 0));
            if (on) {
               player.sendMessage(
                  Component.text(
                     "Tsunami surfing ON: your next Tsunami carries you on a surfboard. Steer left and right to stay on the wave, jump to hop off.",
                     NamedTextColor.DARK_AQUA
                  )
               );
            } else {
               player.sendMessage(Component.text("Tsunami surfing OFF.", NamedTextColor.GRAY));
            }

            return true;
         }
      } else {
         sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
         return true;
      }
   }

   @EventHandler
   public void onSurfInput(PlayerInputEvent event) {
      this.surfInput.put(event.getPlayer().getUniqueId(), event.getInput());
   }

   private static Matrix4f surfMatrix(Matrix4f toBoard, float[] rowMajor) {
      return new Matrix4f(toBoard).mul(new Matrix4f().set(rowMajor).transpose());
   }

   private TheringssmppluginMod.SurfRide startSurf(Player player, Vector fwd) {
      SurfTune.refresh(this.getConfig());
      UUID id = player.getUniqueId();
      if (this.surfRides.containsKey(id)) {
         this.endSurf(player, false);
      }

      TheringssmppluginMod.SurfRide ride = new TheringssmppluginMod.SurfRide(fwd);
      Location at = player.getLocation();
      Location spawnAt = at.clone();
      spawnAt.setYaw(0.0F);
      spawnAt.setPitch(0.0F);
      Matrix4f toBoard = new Matrix4f()
         .rotateY((float)Math.atan2(fwd.getX(), fwd.getZ()))
         .mul(new Matrix4f(0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F))
         .translate(-0.19515625F, -1.95F, 0.0F);
      BlockData wood = Material.STRIPPED_OAK_WOOD.createBlockData();
      if (wood instanceof Orientable grain) {
         grain.setAxis(Axis.X);
      }

      for (float[] rows : SURFBOARD_WOOD) {
         Matrix4f matrix = surfMatrix(toBoard, rows);
         Display part = (Display)at.getWorld().spawn(spawnAt, BlockDisplay.class, e -> {
            e.setBlock(wood);
            e.setPersistent(false);
            e.setTeleportDuration(1);
            e.setTransformationMatrix(matrix);
         });
         this.effectEntities.add(part);
         ride.parts.add(part);
      }

      for (float[] rows : SURFBOARD_WAVES) {
         Matrix4f matrix = surfMatrix(toBoard, rows);
         Display mark = (Display)at.getWorld().spawn(spawnAt, TextDisplay.class, e -> {
            e.text(Component.text("~", TextColor.color(1917765)));
            e.setBillboard(Billboard.FIXED);
            e.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
            e.setLineWidth(210);
            e.setShadowed(false);
            e.setPersistent(false);
            e.setTeleportDuration(1);
            e.setTransformationMatrix(matrix);
         });
         this.effectEntities.add(mark);
         ride.parts.add(mark);
      }

      this.surfRides.put(id, ride);
      at.getWorld().playSound(at, Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1.2F, 1.0F);
      this.msg(player, "Surf's up! Steer left and right, jump to hop off", NamedTextColor.DARK_AQUA);
      return ride;
   }

   private void surfTick(
      TheringssmppluginMod.SurfRide ride, Player player, Location pos, Vector fwd, Vector side, int half, double scale, double speed, int age
   ) {
      if (player.isOnline() && !player.isDead() && player.getWorld().equals(pos.getWorld())) {
         Input input = this.surfInput.get(player.getUniqueId());
         if (input != null && input.isJump() && age >= SurfTune.jumpDelay()) {
            this.endSurf(player, true);
         } else {
            Location pl = player.getLocation();
            double steer = 0.0;
            if (input != null) {
               double yaw = Math.toRadians(pl.getYaw());
               Vector look = new Vector(-Math.sin(yaw), 0.0, Math.cos(yaw));
               Vector left = new Vector(Math.cos(yaw), 0.0, Math.sin(yaw));
               double forward = (input.isForward() ? 1 : 0) - (input.isBackward() ? 1 : 0);
               double leftward = (input.isLeft() ? 1 : 0) - (input.isRight() ? 1 : 0);
               steer = Math.max(-1.0, Math.min(1.0, look.multiply(forward).add(left.multiply(leftward)).dot(side)));
            }

            double maxLat = half - 0.6;
            double lat = pl.toVector().subtract(pos.toVector()).dot(side) + SurfTune.lateralStep(ride, steer);
            lat = Math.max(-maxLat, Math.min(maxLat, lat));
            double slot = Math.min(1.0, -2.0 + age * SurfTune.rampSpeed());
            Location next = pos.clone().add(fwd.clone().multiply(speed + slot)).add(side.clone().multiply(lat));
            int height = this.waveHeight(this.waveColumnScale(Math.round(lat), age - age % 2, scale, half));
            double targetY = Math.floor(this.groundAt(next).getY()) + (height - 1) + 0.7777777777777778 + 0.3;
            targetY = SurfTune.smoothY(ride, targetY, pl.getY());
            Vector velocity = new Vector(SurfTune.follow(next.getX() - pl.getX()), SurfTune.vy(targetY - pl.getY()), SurfTune.follow(next.getZ() - pl.getZ()));
            if (velocity.length() > 2.0) {
               velocity.normalize().multiply(2.0);
            }

            player.setVelocity(velocity);
            player.setFallDistance(0.0F);
            Location boardAt = pl.clone().add(velocity.clone().multiply(SurfTune.boardLead()));
            boardAt.setYaw(SurfTune.boardYaw(ride, fwd));
            boardAt.setPitch(0.0F);

            for (Display part : ride.parts) {
               if (part.isValid()) {
                  part.setTeleportDuration(SurfTune.boardTicks());
                  part.teleport(boardAt);
               }
            }

            Location spray = pl.clone().add(-fwd.getX() * 0.9, 0.1, -fwd.getZ() * 0.9);
            this.emitParticle(pl.getWorld(), Particle.SPLASH, spray, 6, 0.3, 0.1, 0.3, 0.05);
            if (age % 2 == 0) {
               this.emitParticle(pl.getWorld(), Particle.BUBBLE_POP, spray, 2, 0.3, 0.1, 0.3, 0.0);
            }
         }
      } else {
         this.endSurf(player, false);
      }
   }

   private void endSurf(Player player, boolean jumped) {
      TheringssmppluginMod.SurfRide ride = this.surfRides.remove(player.getUniqueId());
      if (ride != null) {
         ride.active = false;

         for (Display part : ride.parts) {
            part.remove();
            this.effectEntities.remove(part);
         }

         if (player.isOnline() && !player.isDead()) {
            this.windSafeUntil.put(player.getUniqueId(), System.currentTimeMillis() + 4000L);
            player.setFallDistance(0.0F);
            if (jumped) {
               player.setVelocity(new Vector(ride.fwd.getX() * 0.35, 0.6, ride.fwd.getZ() * 0.35));
               player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_SPLASH, 1.2F, 1.3F);
               this.emitParticle(player.getWorld(), Particle.SPLASH, player.getLocation().add(0.0, 0.3, 0.0), 25, 0.4, 0.2, 0.4, 0.1);
               this.msg(player, "You hopped off the wave", NamedTextColor.DARK_AQUA);
            } else {
               player.setVelocity(new Vector(ride.fwd.getX() * 0.2, 0.0, ride.fwd.getZ() * 0.2));
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onVolcanicHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
         if (this.activeRings(attacker).contains(TheringssmppluginMod.Ring.VOLCANIC) && !this.isFriend(attacker, victim)) {
            if (this.rollProc(attacker, "volcanic", 0.05)) {
               victim.setFireTicks((int)Math.round(this.ringParam(TheringssmppluginMod.Ring.VOLCANIC, "burnSeconds", 4.0) * 20.0));
               this.emitParticle(victim.getWorld(), Particle.FLAME, victim.getLocation().add(0.0, 1.0, 0.0), 15, 0.3, 0.5, 0.3, 0.02);
            }
         }
      }
   }

   private void tagFurnace(Furnace furnace, Player player, boolean on) {
      if (on) {
         furnace.getPersistentDataContainer().set(this.fastFurnaceKey, PersistentDataType.STRING, player.getUniqueId().toString());
      } else {
         furnace.getPersistentDataContainer().remove(this.fastFurnaceKey);
      }

      furnace.update();
   }

   @EventHandler
   public void onVolcanicFurnaceOpen(InventoryOpenEvent event) {
      if (event.getPlayer() instanceof Player player && event.getInventory().getHolder() instanceof Furnace holder) {
         if (holder.getBlock().getState() instanceof Furnace furnace) {
            boolean var9 = this.hasFastCooking(player);
            String tag = (String)furnace.getPersistentDataContainer().get(this.fastFurnaceKey, PersistentDataType.STRING);
            if (var9 && !player.getUniqueId().toString().equals(tag)) {
               this.tagFurnace(furnace, player, true);
            } else if (!var9 && tag != null) {
               this.tagFurnace(furnace, player, false);
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onVolcanicFurnacePlace(BlockPlaceEvent event) {
      if (this.hasFastCooking(event.getPlayer()) && event.getBlockPlaced().getState() instanceof Furnace furnace) {
         this.tagFurnace(furnace, event.getPlayer(), true);
      }
   }

   @EventHandler
   public void onVolcanicFurnaceSmelt(FurnaceStartSmeltEvent event) {
      if (event.getBlock().getState() instanceof Furnace furnace) {
         String tag = (String)furnace.getPersistentDataContainer().get(this.fastFurnaceKey, PersistentDataType.STRING);
         if (tag != null) {
            try {
               Player owner = Bukkit.getPlayer(UUID.fromString(tag));
               if (owner == null || !this.hasFastCooking(owner)) {
                  return;
               }
            } catch (IllegalArgumentException var5) {
               return;
            }

            event.setTotalCookTime(1);
            this.emitParticle(event.getBlock().getWorld(), Particle.FLAME, event.getBlock().getLocation().add(0.5, 1.1, 0.5), 5, 0.2, 0.1, 0.2, 0.01);
         }
      }
   }

   private static boolean isWaterBlock(Block b) {
      Material type = b.getType();
      return type == Material.WATER
         || type == Material.BUBBLE_COLUMN
         || type == Material.SEAGRASS
         || type == Material.TALL_SEAGRASS
         || type == Material.KELP
         || type == Material.KELP_PLANT
         || b.getBlockData() instanceof Waterlogged wl && wl.isWaterlogged();
   }

   private int boilWater(Location base, int radius) {
      World world = base.getWorld();
      int removed = 0;

      for (int dx = -radius; dx <= radius; dx++) {
         for (int dy = -radius; dy <= radius; dy++) {
            for (int dz = -radius; dz <= radius; dz++) {
               if (dx * dx + dy * dy + dz * dz <= radius * radius) {
                  Block b = world.getBlockAt(base.getBlockX() + dx, base.getBlockY() + dy, base.getBlockZ() + dz);
                  if (isWaterBlock(b)) {
                     if (b.getBlockData() instanceof Waterlogged wl && wl.isWaterlogged()) {
                        wl.setWaterlogged(false);
                        b.setBlockData(wl, false);
                     } else {
                        b.setType(Material.AIR, false);
                     }

                     if (removed++ % 8 == 0) {
                        this.emitParticle(world, Particle.CLOUD, b.getLocation().add(0.5, 0.5, 0.5), 2, 0.3, 0.3, 0.3, 0.02);
                     }
                  }
               }
            }
         }
      }

      return removed;
   }

   private boolean abilityMiniVolcano(Player player) {
      World world = player.getWorld();
      Location base = player.getLocation().clone();
      int radius = this.paramInt(TheringssmppluginMod.Ability.MINI_VOLCANO, "radius", 10);
      world.playSound(base, Sound.ENTITY_GENERIC_EXPLODE, 1.2F, 0.5F);
      world.playSound(base, Sound.BLOCK_LAVA_POP, 1.5F, 0.6F);
      int first = this.boilWater(base, radius);
      this.timed(2, 200, age -> {
         this.emitParticle(world, Particle.LAVA, base, 4, 0.8, 0.2, 0.8, 0.0);
         this.emitParticle(world, Particle.FLAME, base.clone().add(0.0, 0.5, 0.0), 10, 0.6, 0.8, 0.6, 0.08);
         this.emitParticle(world, Particle.LARGE_SMOKE, base.clone().add(0.0, 1.0, 0.0), 4, 0.5, 1.5, 0.5, 0.05);
         if (age < 24) {
            this.circle(base.clone().add(0.0, 0.3, 0.0), 1.0 + age * 0.4, TheringssmppluginMod.Ring.VOLCANIC.dust);
         } else if (age % 20 == 0) {
            this.circle(base.clone().add(0.0, 0.3, 0.0), radius, TheringssmppluginMod.Ring.VOLCANIC.dust);
         }

         if (age % 4 == 0 && this.boilWater(base, radius) > 0) {
            world.playSound(base, Sound.BLOCK_FIRE_EXTINGUISH, 0.4F, 0.8F);
         }

         if (age % 40 == 0) {
            world.playSound(base, Sound.BLOCK_LAVA_AMBIENT, 1.0F, 0.7F);
         }

         return true;
      });
      this.msg(player, first == 0 ? "Mini Volcano! (10s, no water nearby yet)" : "Mini Volcano! (10s)", NamedTextColor.GOLD);
      return true;
   }

   private boolean abilityFireShot(Player player) {
      for (int i = 0; i < this.paramInt(TheringssmppluginMod.Ability.FIRE_SHOT, "rocks", 4); i++) {
         this.later(() -> {
            if (player.isOnline() && !player.isDead()) {
               this.fireRock(player);
            }
         }, i * 4L);
      }

      this.msg(player, "Fire Shot!", NamedTextColor.GOLD);
      return true;
   }

   private void fireRock(Player player) {
      World world = player.getWorld();
      Location eye = player.getEyeLocation();
      Vector dir = eye.getDirection()
         .normalize()
         .add(new Vector((RANDOM.nextDouble() - 0.5) * 0.08, (RANDOM.nextDouble() - 0.5) * 0.08, (RANDOM.nextDouble() - 0.5) * 0.08))
         .normalize();
      Location pos = eye.clone().add(dir.clone().multiply(1.2)).add(0.0, -0.3, 0.0);
      BlockDisplay rock = (BlockDisplay)world.spawn(pos, BlockDisplay.class, d -> {
         d.setBlock(Material.MAGMA_BLOCK.createBlockData());
         d.setPersistent(false);
         d.setTeleportDuration(1);
         d.setTransformation(new Transformation(new Vector3f(-0.2F, -0.2F, -0.2F), new Quaternionf(), new Vector3f(0.4F, 0.4F, 0.4F), new Quaternionf()));
      });
      Vector step = dir.clone().multiply(1.5);
      world.playSound(pos, Sound.ENTITY_BLAZE_SHOOT, 1.0F, 1.2F);
      this.later(rock::remove, 50L);
      this.timed(1, 40, age -> {
         if (rock.isValid() && player.isOnline()) {
            pos.add(step);
            if (!pos.getBlock().isPassable()) {
               this.emitParticle(world, Particle.FLAME, pos, 12, 0.2, 0.2, 0.2, 0.05);
               this.emitParticle(world, Particle.LAVA, pos, 3, 0.2, 0.2, 0.2, 0.0);
               this.fxEmberBurst(pos, true);
               rock.remove();
               return false;
            } else {
               Location spin = pos.clone();
               spin.setYaw(age * 30.0F);
               rock.teleport(spin);
               this.emitParticle(world, Particle.FLAME, pos, 3, 0.1, 0.1, 0.1, 0.01);
               this.emitParticle(world, Particle.SMOKE, pos, 2, 0.1, 0.1, 0.1, 0.01);
               this.fxEmberTrail(pos, age);

               for (LivingEntity target : world.getNearbyLivingEntities(pos, 1.0)) {
                  if (this.isEnemy(player, target)) {
                     RingDamage.hint("FIRE_SHOT");
                     this.abilityDamage(player, target, 2.0);
                     target.setFireTicks(100);
                     this.emitParticle(world, Particle.FLAME, pos, 20, 0.3, 0.3, 0.3, 0.05);
                     this.fxEmberBurst(pos, false);
                     world.playSound(pos, Sound.ENTITY_GENERIC_BURN, 1.0F, 1.2F);
                     rock.remove();
                     return false;
                  }
               }

               return true;
            }
         } else {
            rock.remove();
            return false;
         }
      });
   }

   private boolean abilityMeteorFall(Player player) {
      World world = player.getWorld();
      world.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 0.5F);
      world.playSound(player.getLocation(), Sound.BLOCK_LAVA_AMBIENT, 2.0F, 0.5F);
      this.timed(
         5,
         300,
         age -> {
            if (!player.isOnline() || player.isDead()) {
               return false;
            } else if (age % 15 != 0) {
               return true;
            } else {
               Location center = player.getLocation();
               List<LivingEntity> enemies = this.enemiesNear(player, center, 25.0);
               Location target;
               if (!enemies.isEmpty() && RANDOM.nextDouble() < 0.5) {
                  target = enemies.get(RANDOM.nextInt(enemies.size()))
                     .getLocation()
                     .add((RANDOM.nextDouble() - 0.5) * 3.0, 0.0, (RANDOM.nextDouble() - 0.5) * 3.0);
               } else {
                  double a = RANDOM.nextDouble() * Math.PI * 2.0;
                  double d = 4.0 + RANDOM.nextDouble() * 14.0;
                  target = center.clone().add(Math.cos(a) * d, 0.0, Math.sin(a) * d);
               }

               this.dropMeteor(player, this.groundAt(target.add(0.0, 4.0, 0.0)));
               return true;
            }
         }
      );
      this.msg(player, "Meteor Fall!", NamedTextColor.GOLD);
      return true;
   }

   private void dropMeteor(Player player, Location impact) {
      int total = 0;

      for (TheringssmppluginMod.MeteorType m : METEORS) {
         total += m.weight();
      }

      int roll = RANDOM.nextInt(total);
      TheringssmppluginMod.MeteorType pick = METEORS[0];

      for (TheringssmppluginMod.MeteorType m : METEORS) {
         roll -= m.weight();
         if (roll < 0) {
            pick = m;
            break;
         }
      }

      if (pick.cluster()) {
         for (int i = 0; i < 5; i++) {
            this.later(() -> {
               if (player.isOnline()) {
                  double a = RANDOM.nextDouble() * Math.PI * 2.0;
                  double d = RANDOM.nextDouble() * 4.5;
                  this.launchMeteor(player, this.groundAt(impact.clone().add(Math.cos(a) * d, 4.0, Math.sin(a) * d)), METEOR_PEBBLE);
               }
            }, i * 3L);
         }
      } else {
         this.launchMeteor(player, impact, pick);
      }
   }

   private void launchMeteor(Player player, Location impact, TheringssmppluginMod.MeteorType type) {
      World world = impact.getWorld();
      Location start = impact.clone().add((RANDOM.nextDouble() - 0.5) * 16.0, 30.0, (RANDOM.nextDouble() - 0.5) * 16.0);
      int steps = type.steps();
      Vector path = impact.toVector().subtract(start.toVector());
      Vector trail = path.clone().normalize();
      double scale = type.coreSize() / 2.2;
      int count = 1 + type.chunkCount();
      List<BlockDisplay> parts = new ArrayList<>();
      float[] sizes = new float[count];
      Vector3f[] offsets = new Vector3f[count];
      Quaternionf[] spins = new Quaternionf[count];

      for (int i = 0; i < count; i++) {
         Material material = i == 0 ? type.core() : type.chunks()[RANDOM.nextInt(type.chunks().length)];
         sizes[i] = i == 0 ? type.coreSize() : type.chunkMin() + RANDOM.nextFloat() * (type.chunkMax() - type.chunkMin());
         offsets[i] = i == 0
            ? new Vector3f()
            : new Vector3f((float)RANDOM.nextGaussian(), (float)RANDOM.nextGaussian(), (float)RANDOM.nextGaussian()).normalize().mul(type.coreSize() * 0.55F);
         spins[i] = new Quaternionf().rotateXYZ(RANDOM.nextFloat() * 6.0F, RANDOM.nextFloat() * 6.0F, RANDOM.nextFloat() * 6.0F);
         parts.add((BlockDisplay)world.spawn(start, BlockDisplay.class, e -> {
            e.setBlock(material.createBlockData());
            e.setPersistent(false);
            e.setBrightness(new Brightness(15, 15));
            e.setTeleportDuration(1);
            e.setInterpolationDuration(1);
         }));
      }

      float rx = 0.12F + RANDOM.nextFloat() * 0.15F;
      float ry = 0.12F + RANDOM.nextFloat() * 0.15F;
      float rz = 0.12F + RANDOM.nextFloat() * 0.15F;
      this.later(() -> parts.forEach(Entity::remove), steps + 10L);
      this.timed(1, steps + 2, age -> {
         if (!parts.get(0).isValid()) {
            parts.forEach(Entity::remove);
            return false;
         } else {
            double t = Math.min(1.0, (double)(age + 1) / steps);
            Location at = start.clone().add(path.clone().multiply(t));
            Quaternionf core = new Quaternionf().rotateXYZ(rx * age, ry * age, rz * age);

            for (int i = 0; i < count; i++) {
               BlockDisplay d = parts.get(i);
               Vector3f off = new Vector3f(offsets[i]).rotate(core);
               Quaternionf q = new Quaternionf(core).mul(spins[i]);
               Vector3f shift = new Vector3f(sizes[i] / 2.0F).rotate(q).negate();
               d.setTransformation(new Transformation(shift, q, new Vector3f(sizes[i]), new Quaternionf()));
               d.teleport(at.clone().add(off.x, off.y, off.z));
            }

            double spread = 0.25 + 0.35 * scale;
            int flames = (int)(4.0 + 6.0 * scale) + (type.fireTicks() > 0 ? 8 : 0);
            this.emitParticle(world, Particle.FLAME, at, flames, spread, spread, spread, 0.02);
            this.emitParticle(world, Particle.LARGE_SMOKE, at, (int)(2.0 + 2.0 * scale), spread, spread, spread, 0.01);
            int tailLength = (int)Math.round(3.0 + 3.0 * scale);

            for (int j = 1; j <= tailLength; j++) {
               Location tail = at.clone().subtract(trail.clone().multiply(j * 0.9));
               this.emitParticle(world, Particle.FLAME, tail, 2, spread * 0.5, spread * 0.5, spread * 0.5, 0.01);
               if (j % 2 == 0) {
                  this.emitParticle(world, Particle.LARGE_SMOKE, tail, 1, spread * 0.5, spread * 0.5, spread * 0.5, 0.01);
               }
            }

            if (age % 3 == 0 && scale > 0.6) {
               this.emitParticle(world, Particle.LAVA, at, 2, spread, spread, spread, 0.0);
            }

            if (age == steps / 3) {
               world.playSound(impact, Sound.ITEM_FIRECHARGE_USE, (float)(0.8 + scale), (float)(0.9 - scale * 0.2));
            }

            if (age % 2 == 0) {
               this.circle(impact.clone().add(0.0, 0.2, 0.0), type.radius(), TheringssmppluginMod.Ring.VOLCANIC.dust);
            }

            if (t >= 1.0) {
               parts.forEach(Entity::remove);
               this.meteorImpact(player, impact, type);
               return false;
            } else {
               return true;
            }
         }
      });
   }

   private void meteorImpact(Player player, Location loc, TheringssmppluginMod.MeteorType type) {
      World world = loc.getWorld();
      double radius = type.radius();
      double power = radius / 4.0;
      float pitch = (float)Math.max(0.4, 1.2 - radius * 0.1);
      float volume = (float)Math.min(2.5, 0.8 + radius * 0.2);
      if (radius >= 4.0) {
         this.emitParticle(world, Particle.EXPLOSION_EMITTER, loc, 1, 0.0, 0.0, 0.0, 0.0);
      } else {
         this.emitParticle(world, Particle.EXPLOSION, loc, 1, 0.0, 0.0, 0.0, 0.0);
      }

      this.emitParticle(world, Particle.LAVA, loc, (int)(10.0 + 15.0 * power), radius * 0.4, 0.5, radius * 0.4, 0.0);
      this.emitParticle(world, Particle.FLAME, loc, (int)(20.0 + 30.0 * power), radius * 0.4, 0.5, radius * 0.4, 0.1);
      this.emitParticle(
         world, Particle.BLOCK, loc.clone().add(0.0, 0.5, 0.0), (int)(25.0 + 35.0 * power), radius * 0.4, 0.6, radius * 0.4, 0.1, type.core().createBlockData()
      );
      this.emitParticle(
         world,
         Particle.BLOCK,
         loc.clone().add(0.0, 0.5, 0.0),
         (int)(15.0 + 25.0 * power),
         radius * 0.4,
         0.6,
         radius * 0.4,
         0.1,
         Material.NETHERRACK.createBlockData()
      );
      world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, volume, pitch);
      world.playSound(loc, Sound.BLOCK_LAVA_POP, volume, pitch);
      int waveTicks = (int)Math.max(4L, Math.round(radius * 1.5));
      this.timed(1, waveTicks, age -> {
         double r = 1.0 + (radius - 1.0) * (age + 1) / waveTicks;
         this.circle(loc.clone().add(0.0, 0.3, 0.0), r, TheringssmppluginMod.Ring.VOLCANIC.dust);
         this.emitParticle(world, Particle.FLAME, loc.clone().add(0.0, 0.2, 0.0), 10, r * 0.6, 0.1, r * 0.6, 0.02);
         return true;
      });

      for (LivingEntity target : this.enemiesNear(player, loc, radius)) {
         double var10003 = type.damage();
         RingDamage.hint("METEOR_FALL");
         this.abilityDamage(player, target, var10003);
         if (type.fireTicks() > 0) {
            target.setFireTicks(type.fireTicks());
         }

         Vector away = target.getLocation().toVector().subtract(loc.toVector()).setY(0);
         if (away.lengthSquared() > 0.01) {
            away.normalize().multiply(0.3 + radius * 0.08);
         }

         target.setVelocity(away.setY(0.3 + radius * 0.05));
      }
   }

   private void cycloneDoubleJump(Player player) {
      if (!PsychicRing.movementBlocked(player)) {
         GameMode mode = player.getGameMode();
         if (mode != GameMode.CREATIVE && mode != GameMode.SPECTATOR && !this.frozen.containsKey(player.getUniqueId())) {
            UUID id = player.getUniqueId();
            if (this.doubleJumpReadyAt.getOrDefault(id, 0L) <= System.currentTimeMillis() && !player.getAllowFlight()) {
               player.setAllowFlight(true);
               this.doubleJumpGranted.add(id);
            }
         }
      }
   }

   private void revokeDoubleJump(Player player) {
      if (this.doubleJumpGranted.remove(player.getUniqueId())) {
         GameMode mode = player.getGameMode();
         if (mode == GameMode.SURVIVAL || mode == GameMode.ADVENTURE) {
            player.setFlying(false);
            player.setAllowFlight(false);
         }
      }
   }

   @EventHandler
   public void onCycloneJump(PlayerToggleFlightEvent event) {
      Player player = event.getPlayer();
      UUID id = player.getUniqueId();
      if (event.isFlying() && this.doubleJumpGranted.contains(id)) {
         GameMode mode = player.getGameMode();
         if (mode != GameMode.CREATIVE && mode != GameMode.SPECTATOR && this.activeRings(player).contains(TheringssmppluginMod.Ring.CYCLONE)) {
            event.setCancelled(true);
            player.setFlying(false);
            player.setAllowFlight(false);
            this.doubleJumpGranted.remove(id);
            this.doubleJumpReadyAt
               .put(
                  id,
                  System.currentTimeMillis()
                     + this.cd(player, Math.round(this.ringParam(TheringssmppluginMod.Ring.CYCLONE, "doubleJumpCooldown", 10.0) * 1000.0))
               );
            Vector forward = player.getEyeLocation().getDirection().setY(0);
            if (forward.lengthSquared() > 0.01) {
               forward.normalize().multiply(this.ringParam(TheringssmppluginMod.Ring.CYCLONE, "doubleJumpForward", 1.5));
            }

            player.setVelocity(forward.setY(this.ringParam(TheringssmppluginMod.Ring.CYCLONE, "doubleJumpHeight", 0.95)));
            World world = player.getWorld();
            world.playSound(player.getLocation(), Sound.ENTITY_BREEZE_WIND_BURST, 0.8F, 1.4F);
            this.miniTornado(player);
         }
      }
   }

   private void miniTornado(Player player) {
      World world = player.getWorld();
      DustOptions wind = new DustOptions(Color.fromRGB(235, 245, 255), 0.9F);
      this.timed(1, 18, age -> {
         if (player.isOnline() && !player.isDead()) {
            Location base = player.getLocation();
            double fade = 1.0 - age / 22.0;

            for (int h = 0; h < 6; h++) {
               double r = (0.15 + h * 0.13) * fade;

               for (int k = 0; k < 2; k++) {
                  double a = age * 0.9 + h * 0.8 + k * Math.PI;
                  Location at = base.clone().add(Math.cos(a) * r, -1.6 + h * 0.32, Math.sin(a) * r);
                  this.emitParticle(world, Particle.CLOUD, at, 1, 0.02, 0.02, 0.02, 0.0);
                  if (h % 2 == 0) {
                     this.emitParticle(world, Particle.DUST, at, 1, 0.0, 0.0, 0.0, 0.0, wind);
                  }
               }
            }

            return true;
         } else {
            return false;
         }
      });
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onCycloneFall(EntityDamageEvent event) {
      if (event.getCause() == DamageCause.FALL) {
         Entity entity = event.getEntity();
         Long until = this.windSafeUntil.get(entity.getUniqueId());
         if (until != null && until > System.currentTimeMillis()
            || entity instanceof Player p && this.activeRings(p).contains(TheringssmppluginMod.Ring.CYCLONE)) {
            event.setCancelled(true);
         }
      }
   }

   @EventHandler
   public void onCycloneWindCharge(ProjectileHitEvent event) {
      if (event.getEntity() instanceof WindCharge) {
         Location at = event.getEntity().getLocation();
         this.later(() -> {
            for (Player p : at.getWorld().getNearbyPlayers(at, 4.5)) {
               if (this.activeRings(p).contains(TheringssmppluginMod.Ring.CYCLONE)) {
                  Vector v = p.getVelocity();
                  if (!(v.lengthSquared() < 0.04)) {
                     v.multiply(1.2);
                     v.setY(Math.min(v.getY(), 2.0));
                     p.setVelocity(v);
                  }
               }
            }
         }, 1L);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onCycloneQuiet(GenericGameEvent event) {
      if (event.getEntity() instanceof Player player && this.activeRings(player).contains(TheringssmppluginMod.Ring.CYCLONE)) {
         GameEvent type = event.getEvent();
         if (type == GameEvent.STEP || type == GameEvent.HIT_GROUND || type == GameEvent.SWIM || type == GameEvent.ELYTRA_GLIDE || type == GameEvent.SPLASH) {
            event.setCancelled(true);
         }
      }
   }

   @EventHandler
   public void onCycloneCrops(PlayerInteractEvent event) {
      if (event.getAction() == Action.PHYSICAL) {
         Block block = event.getClickedBlock();
         if (block != null && block.getType() == Material.FARMLAND && this.activeRings(event.getPlayer()).contains(TheringssmppluginMod.Ring.CYCLONE)) {
            event.setCancelled(true);
         }
      }
   }

   private boolean isEly(ItemStack item) {
      return item != null
         && item.getType() == Material.ELYTRA
         && item.hasItemMeta()
         && item.getItemMeta().getPersistentDataContainer().has(this.elyKey, PersistentDataType.BYTE);
   }

   private boolean cmdEly(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         UUID id = player.getUniqueId();
         if (!this.activeRings(player).contains(TheringssmppluginMod.Ring.CYCLONE)) {
            this.msg(player, "You need an active Cyclone Ring.", NamedTextColor.RED);
            return true;
         } else if (this.frozen.containsKey(id)) {
            this.msg(player, "You can't use that while frozen!", NamedTextColor.RED);
            return true;
         } else if (this.elySaved.containsKey(id)) {
            this.msg(player, "Your wings are already out!", NamedTextColor.WHITE);
            return true;
         } else {
            long left = this.elyReadyAt.getOrDefault(id, 0L) - System.currentTimeMillis();
            if (left > 0L) {
               this.msg(player, String.format("Wings recharging (%.1fs)", left / 1000.0), NamedTextColor.RED);
               return true;
            } else {
               int elyTicks = (int)Math.round(this.ringParam(TheringssmppluginMod.Ring.CYCLONE, "elySeconds", 8.0) * 20.0);
               ItemStack wings = new ItemStack(Material.ELYTRA);
               ItemMeta meta = wings.getItemMeta();
               meta.displayName(
                  Component.text("Cyclone Wings", TheringssmppluginMod.Ring.CYCLONE.color, new TextDecoration[]{TextDecoration.BOLD})
                     .decoration(TextDecoration.ITALIC, false)
               );
               meta.lore(List.of(this.plain("Fades after " + num(elyTicks / 20.0) + " seconds", NamedTextColor.GRAY)));
               meta.setUnbreakable(true);
               EquippableComponent worn = meta.getEquippable();
               worn.setSlot(EquipmentSlot.CHEST);
               worn.setModel(new NamespacedKey("theringssmp", "cyclone_wings"));
               meta.setEquippable(worn);
               meta.setGlider(true);
               meta.getPersistentDataContainer().set(this.elyKey, PersistentDataType.BYTE, (byte)1);
               wings.setItemMeta(meta);
               ItemStack old = player.getInventory().getChestplate();
               this.elySaved.put(id, old == null ? new ItemStack(Material.AIR) : old.clone());
               player.getInventory().setChestplate(wings);
               this.elyReadyAt
                  .put(
                     id,
                     System.currentTimeMillis()
                        + elyTicks * 50L
                        + this.cd(player, Math.round(this.ringParam(TheringssmppluginMod.Ring.CYCLONE, "elyCooldown", 10.0) * 1000.0))
                  );
               World world = player.getWorld();
               this.emitParticle(world, Particle.CLOUD, player.getLocation().add(0.0, 1.0, 0.0), 30, 0.5, 0.6, 0.5, 0.05);
               world.playSound(player.getLocation(), Sound.ENTITY_BREEZE_WIND_BURST, 1.0F, 1.1F);
               if (player.isOnGround()) {
                  Vector forward = player.getEyeLocation().getDirection().setY(0);
                  if (forward.lengthSquared() > 0.01) {
                     forward.normalize().multiply(0.4);
                  }

                  player.setVelocity(forward.setY(1.0));
                  this.later(() -> {
                     if (player.isOnline() && this.elySaved.containsKey(id) && !player.isOnGround()) {
                        player.setGliding(true);
                     }
                  }, 6L);
               }

               this.elyTasks.put(id, this.later(() -> this.endEly(player), elyTicks));
               this.msg(player, "Wings out! " + num(elyTicks / 20.0) + " seconds of flight", NamedTextColor.WHITE);
               return true;
            }
         }
      } else {
         sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
         return true;
      }
   }

   private void endEly(Player player) {
      UUID id = player.getUniqueId();
      BukkitTask task = this.elyTasks.remove(id);
      if (task != null) {
         task.cancel();
      }

      ItemStack saved = this.elySaved.remove(id);
      if (saved != null) {
         PlayerInventory inv = player.getInventory();

         for (int i = 0; i <= 40; i++) {
            if (this.isEly(inv.getItem(i))) {
               inv.setItem(i, null);
            }
         }

         if (this.isEly(player.getItemOnCursor())) {
            player.setItemOnCursor(null);
         }

         if (saved.getType() != Material.AIR) {
            ItemStack chest = inv.getChestplate();
            if (chest != null && chest.getType() != Material.AIR) {
               for (ItemStack leftover : inv.addItem(new ItemStack[]{saved}).values()) {
                  player.getWorld().dropItemNaturally(player.getLocation(), leftover);
               }
            } else {
               inv.setChestplate(saved);
            }
         }

         if (player.isOnline()) {
            this.emitParticle(player.getWorld(), Particle.CLOUD, player.getLocation().add(0.0, 1.0, 0.0), 15, 0.4, 0.5, 0.4, 0.03);
            this.msg(player, "Your wings fade away", NamedTextColor.GRAY);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onElyClick(InventoryClickEvent event) {
      if (this.isEly(event.getCurrentItem()) || this.isEly(event.getCursor())) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onElyDrop(PlayerDropItemEvent event) {
      if (this.isEly(event.getItemDrop().getItemStack())) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onElyDeath(PlayerDeathEvent event) {
      Player player = event.getPlayer();
      UUID id = player.getUniqueId();
      BukkitTask task = this.elyTasks.remove(id);
      if (task != null) {
         task.cancel();
      }

      ItemStack saved = this.elySaved.remove(id);
      if (saved != null) {
         event.getDrops().removeIf(this::isEly);
         event.getItemsToKeep().removeIf(this::isEly);
         if (saved.getType() != Material.AIR) {
            if (event.getKeepInventory()) {
               event.getItemsToKeep().add(saved);
            } else {
               event.getDrops().add(saved);
            }
         }
      }
   }

   private boolean abilityGust(Player player) {
      World world = player.getWorld();
      Location base = player.getLocation();
      List<LivingEntity> targets = this.enemiesNear(player, base, this.param(TheringssmppluginMod.Ability.GUST, "radius", 7.0));
      long safeUntil = System.currentTimeMillis() + 8000L;
      world.playSound(base, Sound.ENTITY_BREEZE_WIND_BURST, 1.5F, 0.8F);
      this.timed(1, 10, age -> {
         Location ring = base.clone().add(0.0, 0.4, 0.0);
         this.circle(ring, 1.0 + age * 0.7, TheringssmppluginMod.Ring.CYCLONE.dust);
         this.emitParticle(world, Particle.CLOUD, ring, 12, age * 0.5 + 0.5, 0.2, age * 0.5 + 0.5, 0.02);
         return true;
      });

      for (LivingEntity target : targets) {
         Vector out = target.getLocation().toVector().subtract(base.toVector()).setY(0);
         if (out.lengthSquared() > 0.01) {
            out.normalize().multiply(0.5);
         }

         target.setVelocity(out.setY(1.6));
         this.windSafeUntil.put(target.getUniqueId(), safeUntil);
      }

      Set<UUID> slammed = new HashSet<>();
      Set<UUID> landed = new HashSet<>();
      this.timed(1, 100, age -> {
         boolean pending = false;

         for (LivingEntity target : targets) {
            UUID tid = target.getUniqueId();
            if (target.isValid() && !target.isDead() && !landed.contains(tid)) {
               pending = true;
               if (!slammed.contains(tid)) {
                  if (age >= 22) {
                     slammed.add(tid);
                     target.setVelocity(new Vector(0.0, -2.0, 0.0));
                     this.emitParticle(world, Particle.CLOUD, target.getLocation().add(0.0, 1.0, 0.0), 8, 0.3, 0.5, 0.3, 0.05);
                  }
               } else if (target.isOnGround() && age >= 24 || age >= 60) {
                  landed.add(tid);
                  RingDamage.hint("GUST");
                  this.abilityDamage(player, target, 6.0);
                  Location at = target.getLocation();
                  this.emitParticle(world, Particle.CLOUD, at, 20, 0.5, 0.1, 0.5, 0.1);
                  this.emitParticle(world, Particle.BLOCK, at, 25, 0.5, 0.1, 0.5, 0.0, at.clone().subtract(0.0, 1.0, 0.0).getBlock().getBlockData());
                  world.playSound(at, Sound.ENTITY_GENERIC_EXPLODE, 0.8F, 1.5F);
               }
            }
         }

         return pending;
      });
      this.msg(player, targets.isEmpty() ? "Gust! (no enemies nearby)" : "Gust!", NamedTextColor.WHITE);
      return true;
   }

   private boolean abilityWindDash(Player player) {
      World world = player.getWorld();
      Vector dir = player.getEyeLocation().getDirection().normalize();
      Set<UUID> hit = new HashSet<>();
      double dashSpeed = this.param(TheringssmppluginMod.Ability.WIND_DASH, "speed", 1.9);
      int dashTicks = this.paramInt(TheringssmppluginMod.Ability.WIND_DASH, "dashTicks", 10);
      world.playSound(player.getLocation(), Sound.ENTITY_BREEZE_WIND_BURST, 1.5F, 1.3F);
      this.timed(
         1,
         dashTicks,
         age -> {
            if (player.isOnline() && !player.isDead()) {
               player.setVelocity(dir.clone().multiply(dashSpeed));
               Location at = player.getLocation().add(0.0, 1.0, 0.0);
               this.emitParticle(world, Particle.CLOUD, at, 6, 0.3, 0.4, 0.3, 0.02);
               this.dust(at, TheringssmppluginMod.Ring.CYCLONE.dust, 4, 0.4);

               for (Location center : new Location[]{at, at.clone().add(dir.clone().multiply(1.5))}) {
                  Block middle = center.getBlock();

                  for (int dx = -1; dx <= 1; dx++) {
                     for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                           Block b = middle.getRelative(dx, dy, dz);
                           if (b.getType() == Material.COBWEB) {
                              b.setType(Material.AIR);
                              this.emitParticle(
                                 world, Particle.BLOCK, b.getLocation().add(0.5, 0.5, 0.5), 8, 0.3, 0.3, 0.3, 0.0, Material.COBWEB.createBlockData()
                              );
                           }
                        }
                     }
                  }
               }

               for (LivingEntity target : world.getNearbyLivingEntities(at, 1.8)) {
                  if (this.isEnemy(player, target) && hit.add(target.getUniqueId())) {
                     RingDamage.hint("WIND_DASH");
                     this.abilityDamage(player, target, 8.0);
                     target.setVelocity(dir.clone().multiply(0.6).setY(0.4));
                     this.emitParticle(world, Particle.CLOUD, target.getLocation().add(0.0, 1.0, 0.0), 15, 0.3, 0.5, 0.3, 0.1);
                     world.playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 1.2F);
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      );
      this.later(() -> {
         if (player.isOnline()) {
            player.setVelocity(player.getVelocity().multiply(0.3));
         }
      }, dashTicks + 1L);
      this.msg(player, "Wind Dash!", NamedTextColor.WHITE);
      return true;
   }

   private void holdByTornado(LivingEntity target) {
      this.tornadoHeld.add(target.getUniqueId());
      if (target instanceof Player p && !p.getAllowFlight() && (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE)) {
         this.tornadoFlight.add(p.getUniqueId());
         p.setAllowFlight(true);
      }
   }

   private void releaseTornadoHold(UUID id) {
      this.tornadoHeld.remove(id);
      if (this.tornadoFlight.remove(id)) {
         Player p = Bukkit.getPlayer(id);
         if (p != null) {
            p.setFlying(false);
            p.setAllowFlight(false);
         }
      }
   }

   private void tornadoLetGo(UUID tid, Location center, Vector fallback) {
      this.releaseTornadoHold(tid);
      if (Bukkit.getEntity(tid) instanceof LivingEntity living && living.isValid() && !living.isDead()) {
         this.windSafeUntil.put(tid, System.currentTimeMillis() + 4000L);
         Vector away = living.getLocation().toVector().subtract(center.toVector()).setY(0);
         away = away.lengthSquared() < 0.01 ? fallback.clone() : away.normalize();
         living.setVelocity(away.multiply(0.7).setY(0.25));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onTornadoFlightToggle(PlayerToggleFlightEvent event) {
      if (this.tornadoHeld.contains(event.getPlayer().getUniqueId())) {
         event.setCancelled(true);
      }
   }

   private boolean abilityTornado(Player player) {
      World world = player.getWorld();
      Location pos = this.groundAt(player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(4)));
      Map<UUID, Double> dealt = new HashMap<>();
      Map<UUID, double[]> caught = new LinkedHashMap<>();
      Map<UUID, Integer> freeUntil = new HashMap<>();
      Vector facing = player.getEyeLocation().getDirection().setY(0);
      if (facing.lengthSquared() < 1.0E-4) {
         facing = new Vector(0, 0, 1);
      }

      Vector travel = facing.normalize().multiply(0.09375);
      BlockData found = pos.clone().subtract(0.0, 1.0, 0.0).getBlock().getBlockData();
      BlockData debris = found.getMaterial().isAir() ? Material.DIRT.createBlockData() : found;
      List<BlockData> palette = new ArrayList<>();
      palette.add(debris);

      for (int i = 0; i < 6; i++) {
         Location sample = this.groundAt(pos.clone().add(RANDOM.nextInt(7) - 3, 0.0, RANDOM.nextInt(7) - 3));
         BlockData data = sample.clone().subtract(0.0, 0.5, 0.0).getBlock().getBlockData();
         palette.add(!data.getMaterial().isAir() && data.getMaterial() != Material.WATER ? data : debris);
      }

      int pieces = 18;
      BlockDisplay[] chunks = new BlockDisplay[18];
      double[] phase = new double[18];
      double[] spinRate = new double[18];

      for (int i = 0; i < 18; i++) {
         float size = 0.3F + RANDOM.nextFloat() * 0.35F;
         BlockData data = palette.get(RANDOM.nextInt(palette.size()));
         chunks[i] = (BlockDisplay)world.spawn(
            pos,
            BlockDisplay.class,
            d -> {
               d.setBlock(data);
               d.setPersistent(false);
               d.setTeleportDuration(2);
               d.setTransformation(
                  new Transformation(
                     new Vector3f(-size / 2.0F, -size / 2.0F, -size / 2.0F), new Quaternionf(), new Vector3f(size, size, size), new Quaternionf()
                  )
               );
            }
         );
         this.effectEntities.add(chunks[i]);
         phase[i] = RANDOM.nextDouble();
         spinRate[i] = 0.35 + RANDOM.nextDouble() * 0.5;
      }

      AtomicBoolean over = new AtomicBoolean(false);
      Runnable end = () -> {
         if (over.compareAndSet(false, true)) {
            for (BlockDisplay chunk : chunks) {
               chunk.remove();
               this.effectEntities.remove(chunk);
            }

            for (UUID tid : caught.keySet()) {
               this.tornadoLetGo(tid, pos, travel);
            }

            caught.clear();
         }
      };
      this.later(end, 162L);
      world.playSound(pos, Sound.ENTITY_BREEZE_WIND_BURST, 1.5F, 0.6F);
      this.timed(
         1,
         160,
         age -> {
            if (player.isOnline() && !player.isDead()) {
               pos.add(travel);
               if (age % 3 == 0) {
                  pos.setY(this.groundAt(pos).getY());
               }

               for (int h = 0; h < 12; h++) {
                  double r = 0.5 + h * 0.42;

                  for (int k = 0; k < 3; k++) {
                     double a = age * 0.6 + h * 0.9 + k * Math.PI * 2.0 / 3.0;
                     this.emitParticle(world, Particle.CLOUD, pos.clone().add(Math.cos(a) * r, h * 0.85, Math.sin(a) * r), 1, 0.08, 0.08, 0.08, 0.0);
                  }

                  if (h % 2 == 0) {
                     this.emitParticle(
                        world,
                        Particle.DUST,
                        pos.clone().add(Math.cos(age * 0.45 + h) * (r + 0.6), h * 0.85, Math.sin(age * 0.45 + h) * (r + 0.6)),
                        2,
                        0.2,
                        0.2,
                        0.2,
                        0.0,
                        new DustOptions(Color.fromRGB(190, 200, 205), 1.3F)
                     );
                  }
               }

               this.emitParticle(world, Particle.BLOCK, pos.clone().add(0.0, 0.3, 0.0), 8, 1.6, 0.2, 1.6, 0.0, debris);
               this.emitParticle(world, Particle.CLOUD, pos.clone().add(0.0, 0.4, 0.0), 4, 1.3, 0.1, 1.3, 0.02);

               for (int i = 0; i < 18; i++) {
                  if (chunks[i].isValid()) {
                     double rise = (age * 0.018 + phase[i]) % 1.0;
                     double h = rise * 9.0;
                     double r = 0.7 + h * 0.42 + Math.sin(age * 0.2 + i) * 0.3;
                     double a = age * spinRate[i] + phase[i] * 6.28;
                     Location at = pos.clone().add(Math.cos(a) * r, h + 0.3, Math.sin(a) * r);
                     at.setYaw(age * 17 + i * 40);
                     at.setPitch(age * 11 + i * 25);
                     chunks[i].teleport(at);
                  }
               }

               if (age % 15 == 0) {
                  world.playSound(pos, Sound.ENTITY_BREEZE_WHIRL, 1.2F, 0.7F);
               }

               for (LivingEntity target : world.getNearbyLivingEntities(pos.clone().add(0.0, 4.0, 0.0), 5.5, 8.0, 5.5)) {
                  if (this.isEnemy(player, target) && !caught.containsKey(target.getUniqueId()) && freeUntil.getOrDefault(target.getUniqueId(), -1) <= age) {
                     Vector rel = target.getLocation().toVector().subtract(pos.toVector());
                     if (!(Math.hypot(rel.getX(), rel.getZ()) > 5.2)) {
                        caught.put(target.getUniqueId(), new double[]{RANDOM.nextDouble() * Math.PI * 2.0, age});
                        this.holdByTornado(target);
                        world.playSound(target.getLocation(), Sound.ENTITY_BREEZE_WIND_BURST, 1.0F, 1.2F);
                     }
                  }
               }

               Iterator<Entry<UUID, double[]>> it = caught.entrySet().iterator();

               while (it.hasNext()) {
                  Entry<UUID, double[]> entry = it.next();
                  UUID tid = entry.getKey();
                  if (Bukkit.getEntity(tid) instanceof LivingEntity targetx && targetx.isValid() && !targetx.isDead()) {
                     double ph = entry.getValue()[0];
                     double lift = Math.min(1.0, age / 16.0);
                     double hover = 1.8 + lift * (2.6 + 1.6 * Math.sin(age * 0.07 + ph));
                     double radius = 1.7 + 0.5 * Math.sin(age * 0.11 + ph);
                     double a = age * 0.3 + ph;
                     Location want = pos.clone().add(Math.cos(a) * radius, hover, Math.sin(a) * radius);
                     Vector move = want.toVector().subtract(targetx.getLocation().toVector());
                     if (!(move.length() > 7.0) && !(age - entry.getValue()[1] > 70.0)) {
                        move.multiply(0.5);
                        if (move.length() > 1.1) {
                           move.normalize().multiply(1.1);
                        }

                        targetx.setVelocity(move);
                        targetx.setFallDistance(0.0F);
                        this.windSafeUntil.put(tid, System.currentTimeMillis() + 3000L);
                        if (age % 10 == 0) {
                           double done = dealt.getOrDefault(tid, 0.0);
                           if (done < 12.0) {
                              double amount = Math.min(1.0, 12.0 - done);
                              dealt.put(tid, done + amount);
                              targetx.setNoDamageTicks(0);
                              RingDamage.hint("TORNADO");
                              this.abilityDamage(player, targetx, amount);
                              this.emitParticle(world, Particle.BLOCK, targetx.getLocation().add(0.0, 1.0, 0.0), 8, 0.3, 0.5, 0.3, 0.0, debris);
                              world.playSound(targetx.getLocation(), Sound.BLOCK_STONE_HIT, 1.0F, 0.8F);
                           }
                        }
                     } else {
                        this.tornadoLetGo(tid, pos, travel);
                        freeUntil.put(tid, age + 50);
                        it.remove();
                     }
                  } else {
                     this.releaseTornadoHold(tid);
                     it.remove();
                  }
               }

               return true;
            } else {
               end.run();
               return false;
            }
         }
      );
      this.msg(player, "Tornado!", NamedTextColor.WHITE);
      return true;
   }

   private NamespacedKey abstractStashKey() {
      return new NamespacedKey(this, "abstraction_stash");
   }

   private NamespacedKey abstractItemKey() {
      return new NamespacedKey(this, "abstraction_slot");
   }

   private boolean isAbstracted(Player player) {
      return this.abstracted.containsKey(player.getUniqueId());
   }

   private Vector facingOf(float yaw) {
      return new Location(null, 0.0, 0.0, 0.0, yaw, 0.0F).getDirection().setY(0).normalize();
   }

   private ItemStack packModelItem(String model) {
      ItemStack item = new ItemStack(Material.PAPER);
      ItemMeta meta = item.getItemMeta();
      meta.setItemModel(new NamespacedKey("theringssmp", model));
      item.setItemMeta(meta);
      return item;
   }

   private void centerBox(TheringssmppluginMod.DoorSet set, BlockData data, float cx, float cy, float cz, float sx, float sy, float sz, float rotZDeg) {
      Quaternionf rot = new Quaternionf().rotateZ((float)Math.toRadians(rotZDeg));
      Vector3f half = new Vector3f(sx / 2.0F, sy / 2.0F, sz / 2.0F);
      rot.transform(half);
      BlockDisplay display = (BlockDisplay)set.base.getWorld().spawn(set.base, BlockDisplay.class, e -> {
         e.setBlock(data);
         e.setPersistent(false);
         e.setShadowRadius(0.0F);
         e.setTransformation(new Transformation(new Vector3f(cx - half.x, cy - half.y, cz - half.z), rot, new Vector3f(sx, sy, sz), new Quaternionf()));
      });
      set.parts.add(display);
      this.effectEntities.add(display);
   }

   private void doorText(TheringssmppluginMod.DoorSet set, String text, float cx, float cy, float cz, float scale) {
      TextDisplay display = (TextDisplay)set.base.getWorld().spawn(set.base, TextDisplay.class, e -> {
         e.text(Component.text(text, NamedTextColor.WHITE, new TextDecoration[]{TextDecoration.BOLD}));
         e.setBillboard(Billboard.FIXED);
         e.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
         e.setShadowed(false);
         e.setPersistent(false);
         e.setBrightness(new Brightness(15, 15));
         e.setTransformation(new Transformation(new Vector3f(cx, cy, cz), new Quaternionf(), new Vector3f(scale, scale, scale), new Quaternionf()));
      });
      set.parts.add(display);
      this.effectEntities.add(display);
   }

   private TheringssmppluginMod.DoorSet buildDoor(Location base, boolean exit) {
      TheringssmppluginMod.DoorSet set = new TheringssmppluginMod.DoorSet(base);
      BlockData red = Material.RED_CONCRETE.createBlockData();
      BlockData ridge = Material.RED_WOOL.createBlockData();
      BlockData white = Material.WHITE_CONCRETE.createBlockData();
      BlockData black = Material.BLACK_CONCRETE.createBlockData();
      this.centerBox(set, red, 0.0F, 1.0F, 0.0F, 1.0F, 2.0F, 0.14F, 0.0F);
      this.centerBox(set, ridge, 0.0F, 1.92F, 0.0775F, 0.84F, 0.025F, 0.015F, 0.0F);
      this.centerBox(set, ridge, 0.0F, 0.08F, 0.0775F, 0.84F, 0.025F, 0.015F, 0.0F);
      this.centerBox(set, ridge, -0.4175F, 1.0F, 0.0775F, 0.025F, 1.815F, 0.015F, 0.0F);
      this.centerBox(set, ridge, 0.4175F, 1.0F, 0.0775F, 0.025F, 1.815F, 0.015F, 0.0F);
      this.centerBox(set, white, 0.0F, 1.58F, 0.0775F, 0.64F, 0.48F, 0.015F, 0.0F);
      this.centerBox(set, red, 0.0F, 1.58F, 0.0925F, 0.6F, 0.44F, 0.015F, 0.0F);
      float z = 0.1075F;
      this.centerBox(set, white, -0.2525F, 1.59F, 0.1075F, 0.025F, 0.34F, 0.015F, 0.0F);
      this.centerBox(set, white, -0.2025F, 1.7475F, 0.1075F, 0.115F, 0.025F, 0.015F, 0.0F);
      this.centerBox(set, white, -0.2275F, 1.4325F, 0.1075F, 0.065F, 0.025F, 0.015F, 0.0F);
      this.centerBox(set, white, -0.115F, 1.72F, 0.1075F, 0.055F, 0.055F, 0.015F, 0.0F);
      this.centerBox(set, white, -0.13F, 1.6F, 0.1075F, 0.035F, 0.17F, 0.015F, -20.0F);
      this.centerBox(set, white, -0.085F, 1.64F, 0.1075F, 0.12F, 0.028F, 0.015F, -30.0F);
      this.centerBox(set, white, -0.155F, 1.64F, 0.1075F, 0.12F, 0.028F, 0.015F, 30.0F);
      this.centerBox(set, white, -0.105F, 1.465F, 0.1075F, 0.03F, 0.115F, 0.015F, 38.0F);
      this.centerBox(set, white, -0.17F, 1.465F, 0.1075F, 0.03F, 0.115F, 0.015F, -34.0F);
      if (exit) {
         this.doorText(set, "EXIT", 0.12F, 1.535F, 0.125F, 0.45F);
      } else {
         this.doorText(set, "EXIT", 0.12F, 1.615F, 0.125F, 0.45F);
         this.centerBox(set, white, 0.125F, 1.5F, 0.1075F, 0.2F, 0.026F, 0.015F, 0.0F);
         this.centerBox(set, white, 0.215F, 1.535F, 0.1075F, 0.09F, 0.026F, 0.015F, -45.0F);
         this.centerBox(set, white, 0.215F, 1.465F, 0.1075F, 0.09F, 0.026F, 0.015F, 45.0F);
      }

      this.centerBox(set, black, 0.33F, 0.97F, 0.085F, 0.07F, 0.26F, 0.03F, 0.0F);
      this.centerBox(set, black, 0.2F, 0.97F, 0.13F, 0.28F, 0.045F, 0.05F, 0.0F);
      base.getWorld().playSound(base, Sound.BLOCK_IRON_DOOR_OPEN, 1.2F, 0.8F);
      this.emitParticle(base.getWorld(), Particle.REVERSE_PORTAL, base.clone().add(0.0, 1.0, 0.0), 30, 0.4, 0.8, 0.4, 0.05);
      return set;
   }

   private void removeDoor(TheringssmppluginMod.DoorSet set) {
      if (set != null) {
         for (Entity part : set.parts) {
            part.remove();
            this.effectEntities.remove(part);
         }

         set.parts.clear();
      }
   }

   private Location doorSpot(Player player) {
      Location eye = player.getEyeLocation();
      RayTraceResult hit = player.getWorld().rayTraceBlocks(eye, eye.getDirection(), 40.0, FluidCollisionMode.NEVER, true);
      if (hit != null && hit.getHitPosition() != null) {
         Location spot = hit.getHitPosition().toLocation(player.getWorld());
         if (hit.getHitBlockFace() != null && hit.getHitBlockFace() != BlockFace.UP) {
            spot = this.groundAt(spot.add(hit.getHitBlockFace().getDirection().multiply(0.3)));
         }

         spot.add(0.0, 0.05, 0.0);
         if (spot.getBlock().isPassable() && spot.clone().add(0.0, 1.6, 0.0).getBlock().isPassable()) {
            spot.setYaw(player.getLocation().getYaw() + 180.0F);
            spot.setPitch(0.0F);
            return spot;
         } else {
            this.msg(player, "No room for a door there.", NamedTextColor.RED);
            return null;
         }
      } else {
         this.msg(player, "Look at a block (up to 40 blocks away).", NamedTextColor.RED);
         return null;
      }
   }

   private boolean abilityExitDoor(Player player) {
      UUID id = player.getUniqueId();
      Location spot = this.doorSpot(player);
      if (spot == null) {
         return false;
      } else {
         World world = spot.getWorld();
         TheringssmppluginMod.DoorSet first = this.pendingExit.get(id);
         if (first == null || !first.base.getWorld().equals(world)) {
            this.removeDoor(first);
            TheringssmppluginMod.DoorSet exit = this.buildDoor(spot, true);
            this.pendingExit.put(id, exit);
            this.msg(player, "Exit placed. Use Exit Door again to place the Entrance.", NamedTextColor.GREEN);
            return false;
         } else if (spot.distanceSquared(first.base) < 4.0) {
            this.msg(player, "Place the Entrance further away from the Exit.", NamedTextColor.RED);
            return false;
         } else {
            this.pendingExit.remove(id);
            TheringssmppluginMod.DoorSet entrance = this.buildDoor(spot, false);
            Location dest = first.base.clone().add(this.facingOf(first.base.getYaw()).multiply(1.3));
            dest.setYaw(first.base.getYaw());
            dest.setPitch(0.0F);
            Location in = entrance.base.clone().add(0.0, 1.0, 0.0);
            Location exitIn = first.base.clone().add(0.0, 1.0, 0.0);
            Location destEntrance = entrance.base.clone().add(this.facingOf(entrance.base.getYaw()).multiply(1.3));
            destEntrance.setYaw(entrance.base.getYaw());
            destEntrance.setPitch(0.0F);
            DustOptions glow = new DustOptions(Color.fromRGB(255, 60, 60), 1.3F);
            this.timed(
               1,
               101,
               age -> {
                  if (age >= 100) {
                     world.playSound(first.base, Sound.BLOCK_IRON_DOOR_CLOSE, 1.3F, 0.8F);
                     world.playSound(entrance.base, Sound.BLOCK_IRON_DOOR_CLOSE, 1.3F, 0.8F);
                     this.emitParticle(world, Particle.LARGE_SMOKE, first.base.clone().add(0.0, 1.0, 0.0), 15, 0.3, 0.8, 0.3, 0.02);
                     this.emitParticle(world, Particle.LARGE_SMOKE, entrance.base.clone().add(0.0, 1.0, 0.0), 15, 0.3, 0.8, 0.3, 0.02);
                     this.removeDoor(first);
                     this.removeDoor(entrance);
                     return false;
                  } else {
                     if (age % 4 == 0) {
                        this.emitParticle(world, Particle.REVERSE_PORTAL, in, 4, 0.3, 0.8, 0.3, 0.05);
                        this.emitParticle(world, Particle.REVERSE_PORTAL, exitIn, 4, 0.3, 0.8, 0.3, 0.05);
                        this.emitParticle(world, Particle.DUST, first.base.clone().add(0.0, 1.0, 0.0), 3, 0.3, 0.8, 0.3, 0.0, glow);
                     }

                     if (age % 20 == 0) {
                        Player p = Bukkit.getPlayer(id);
                        if (p != null) {
                           this.msg(p, "Exit door open: " + (5 - age / 20) + "s", NamedTextColor.RED);
                        }
                     }

                     long now = System.currentTimeMillis();

                     for (int door = 0; door < 2; door++) {
                        Location from = door == 0 ? in : exitIn;
                        Location to = door == 0 ? dest : destEntrance;

                        for (LivingEntity e : world.getNearbyLivingEntities(from, 0.9, 1.1, 0.9)) {
                           if (!(e instanceof ArmorStand)
                              && !e.isDead()
                              && !(e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR)
                              && this.doorTeleportReadyAt.getOrDefault(e.getUniqueId(), 0L) <= now) {
                              this.doorTeleportReadyAt.put(e.getUniqueId(), now + 1500L);
                              this.emitParticle(world, Particle.PORTAL, e.getLocation().add(0.0, 1.0, 0.0), 25, 0.3, 0.6, 0.3, 0.3);
                              world.playSound(e.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 0.7F);
                              e.setVelocity(new Vector());
                              e.teleport(to);
                              world.playSound(to, Sound.BLOCK_IRON_DOOR_OPEN, 1.0F, 1.1F);
                              this.emitParticle(world, Particle.PORTAL, to.clone().add(0.0, 1.0, 0.0), 25, 0.3, 0.6, 0.3, 0.3);
                           }
                        }
                     }

                     return true;
                  }
               }
            );
            this.later(() -> this.doorTeleportReadyAt.keySet().removeIf(k -> Bukkit.getEntity(k) == null), 140L);
            this.msg(player, "Entrance placed! Both doors work for 5s - step through either one, anyone can follow you.", NamedTextColor.RED);
            return true;
         }
      }
   }

   private void syrupJumpLock(LivingEntity entity, boolean on) {
      AttributeInstance instance = entity.getAttribute(Attribute.JUMP_STRENGTH);
      if (instance != null) {
         NamespacedKey key = new NamespacedKey(this, "syrup_nojump");
         AttributeModifier existing = null;

         for (AttributeModifier modifier : instance.getModifiers()) {
            if (key.equals(modifier.getKey())) {
               existing = modifier;
            }
         }

         if (on && existing == null) {
            instance.addTransientModifier(new AttributeModifier(key, -1.0, Operation.MULTIPLY_SCALAR_1, EquipmentSlotGroup.ANY));
         } else if (!on && existing != null) {
            instance.removeModifier(existing);
         }
      }
   }

   private boolean abilityMapleSyrup(Player player) {
      World world = player.getWorld();
      Location eye = player.getEyeLocation();
      Location target = this.groundAt(this.aimPoint(player, this.param(TheringssmppluginMod.Ability.MAPLE_SYRUP, "range", 25.0)));
      Location start = eye.clone().add(eye.getDirection().multiply(0.8)).add(0.0, -0.3, 0.0);
      int flight = (int)Math.max(6.0, Math.min(22.0, start.distance(target) / 1.2));
      ItemDisplay bottle = (ItemDisplay)world.spawn(start, ItemDisplay.class, d -> {
         d.setItemStack(this.packModelItem("maple_syrup_bottle"));
         d.setPersistent(false);
         d.setTeleportDuration(1);
         d.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(0.9F, 0.9F, 0.9F), new Quaternionf()));
      });
      this.effectEntities.add(bottle);
      world.playSound(start, Sound.ENTITY_SNOWBALL_THROW, 1.0F, 0.7F);
      this.timed(1, flight + 2, age -> {
         if (age < flight && bottle.isValid()) {
            double t = (double)age / flight;
            Location pos = start.clone().add(target.clone().subtract(start).toVector().multiply(t));
            pos.add(0.0, Math.sin(Math.PI * t) * Math.min(3.0, start.distance(target) * 0.25), 0.0);
            pos.setYaw(age * 45.0F);
            bottle.teleport(pos);
            this.emitParticle(world, Particle.DRIPPING_HONEY, pos, 1, 0.1, 0.1, 0.1, 0.0);
            return true;
         } else {
            bottle.remove();
            this.effectEntities.remove(bottle);
            this.mapleSplat(player, target);
            return false;
         }
      });
      this.msg(player, "Maple Syrup!", NamedTextColor.GOLD);
      return true;
   }

   private void mapleSplat(Player owner, Location center) {
      World world = center.getWorld();
      double radius = 3.5;
      Random random = new Random();
      List<ItemDisplay> blobs = new ArrayList<>();
      ItemStack syrup = this.packModelItem("maple_syrup_puddle");
      ItemStack dark = this.packModelItem("maple_syrup_puddle_dark");
      Location spawnAt = center.clone();
      spawnAt.setYaw(0.0F);
      spawnAt.setPitch(0.0F);

      for (int i = 0; i < 16; i++) {
         double angle = random.nextDouble() * Math.PI * 2.0;
         double dist = i == 0 ? 0.0 : Math.sqrt(random.nextDouble()) * 2.5;
         float size = i == 0 ? 3.4F : 1.2F + random.nextFloat() * 1.4F;
         float x = (float)(Math.cos(angle) * dist);
         float z = (float)(Math.sin(angle) * dist);
         float y = 0.02F + i * 0.003F;
         Quaternionf rot = new Quaternionf().rotateY(random.nextFloat() * 6.28F);
         Transformation full = new Transformation(new Vector3f(x, y + 0.02F, z), rot, new Vector3f(size, 0.04F, size), new Quaternionf());
         boolean darkPatch = i % 3 == 1;
         ItemDisplay blob = (ItemDisplay)world.spawn(spawnAt, ItemDisplay.class, e -> {
            e.setItemStack(darkPatch ? dark : syrup);
            e.setPersistent(false);
            e.setShadowRadius(0.0F);
            e.setTransformation(new Transformation(new Vector3f(x, y + 0.02F, z), new Quaternionf(), new Vector3f(0.01F, 0.01F, 0.01F), new Quaternionf()));
         });
         blobs.add(blob);
         this.effectEntities.add(blob);
         this.later(() -> {
            if (blob.isValid()) {
               blob.setInterpolationDelay(0);
               blob.setInterpolationDuration(6);
               blob.setTransformation(full);
            }
         }, 1L);
      }

      world.playSound(center, Sound.BLOCK_HONEY_BLOCK_PLACE, 1.5F, 0.6F);
      world.playSound(center, Sound.ENTITY_SLIME_SQUISH, 1.2F, 0.5F);
      this.emitParticle(world, Particle.FALLING_HONEY, center.clone().add(0.0, 0.5, 0.0), 40, 1.5, 0.3, 1.5, 0.0);
      Map<UUID, LivingEntity> stuck = new HashMap<>();
      this.timed(2, 120, age -> {
         Set<UUID> now = new HashSet<>();

         for (LivingEntity e : world.getNearbyLivingEntities(center, 3.5, 1.6, 3.5)) {
            if (this.isEnemy(owner, e)) {
               double dx = e.getLocation().getX() - center.getX();
               double dz = e.getLocation().getZ() - center.getZ();
               if (!(dx * dx + dz * dz > 12.25)) {
                  now.add(e.getUniqueId());
                  e.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20, 1, true, false, true));
                  if (stuck.put(e.getUniqueId(), e) == null) {
                     this.syrupJumpLock(e, true);
                     world.playSound(e.getLocation(), Sound.BLOCK_HONEY_BLOCK_SLIDE, 1.0F, 0.6F);
                  }

                  if (age % 8 == 0) {
                     this.emitParticle(world, Particle.LANDING_HONEY, e.getLocation().add(0.0, 0.3, 0.0), 6, 0.3, 0.2, 0.3, 0.0);
                  }
               }
            }
         }

         stuck.entrySet().removeIf(entry -> {
            if (now.contains(entry.getKey())) {
               return false;
            } else {
               this.syrupJumpLock(entry.getValue(), false);
               return true;
            }
         });
         if (age % 6 == 0) {
            this.emitParticle(world, Particle.FALLING_HONEY, center.clone().add(0.0, 0.6, 0.0), 3, 1.75, 0.2, 1.75, 0.0);
         }

         if (age == 110) {
            for (ItemDisplay blobx : blobs) {
               if (blobx.isValid()) {
                  Transformation t = blobx.getTransformation();
                  blobx.setInterpolationDelay(0);
                  blobx.setInterpolationDuration(10);
                  blobx.setTransformation(new Transformation(t.getTranslation(), t.getLeftRotation(), new Vector3f(0.01F, 0.01F, 0.01F), t.getRightRotation()));
               }
            }
         }

         return true;
      });
      this.later(() -> {
         for (LivingEntity e : stuck.values()) {
            this.syrupJumpLock(e, false);
         }

         stuck.clear();

         for (ItemDisplay blobx : blobs) {
            blobx.remove();
            this.effectEntities.remove(blobx);
         }
      }, 124L);
   }

   private ItemStack abstractionItem(int index, String name, String text, String model) {
      ItemStack item = new ItemStack(Material.PHANTOM_MEMBRANE);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(
         Component.text(index + 1 + ". " + name, NamedTextColor.LIGHT_PURPLE, new TextDecoration[]{TextDecoration.BOLD})
            .decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(List.of(this.plain(text, NamedTextColor.GRAY), this.plain("Right-click or /ability " + (index + 1), NamedTextColor.DARK_GRAY)));
      meta.setItemModel(new NamespacedKey("theringssmp", "abstraction_" + model));
      meta.setMaxStackSize(1);
      meta.getPersistentDataContainer().set(this.abstractItemKey(), PersistentDataType.INTEGER, index);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack abstractionOverlayItem() {
      ItemStack item = new ItemStack(Material.PAPER);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text("Abstraction", NamedTextColor.DARK_PURPLE));
      meta.setItemModel(new NamespacedKey("theringssmp", "abstraction_overlay"));
      EquippableComponent equippable = meta.getEquippable();
      equippable.setSlot(EquipmentSlot.HEAD);
      equippable.setCameraOverlay(new NamespacedKey("theringssmp", "misc/abstraction_overlay"));
      meta.setEquippable(equippable);
      item.setItemMeta(meta);
      return item;
   }

   private boolean abilityAbstraction(final Player player) {
      final UUID id = player.getUniqueId();
      if (this.abstracted.containsKey(id)) {
         return false;
      } else {
         if (player.isInsideVehicle()) {
            player.leaveVehicle();
         }

         player.closeInventory();
         PlayerInventory inv = player.getInventory();
         player.getPersistentDataContainer().set(this.abstractStashKey(), PersistentDataType.BYTE_ARRAY, ItemStack.serializeItemsAsBytes(inv.getContents()));
         inv.clear();
         inv.setItem(0, this.abstractionItem(0, MONSTER_NAMES[0], "Lunge forward and maul enemies in your way", "pounce"));
         inv.setItem(1, this.abstractionItem(1, MONSTER_NAMES[1], "A scream that blinds, slows and throws enemies back", "screech"));
         inv.setItem(2, this.abstractionItem(2, MONSTER_NAMES[2], "Glitch to the enemy you look at, or forward", "rift"));
         inv.setHeldItemSlot(0);
         inv.setHelmet(this.abstractionOverlayItem());
         final TheringssmppluginMod.Abstraction state = new TheringssmppluginMod.Abstraction();
         this.abstracted.put(id, state);
         this.abstractionStats(player, true);
         Location at = player.getLocation();
         at.setPitch(0.0F);
         World world = player.getWorld();
         world.playSound(at, Sound.ENTITY_WARDEN_ROAR, 1.6F, 0.6F);
         world.playSound(at, Sound.ENTITY_ENDERMAN_SCREAM, 1.2F, 0.4F);
         this.emitParticle(world, Particle.DUST, at.clone().add(0.0, 1.0, 0.0), 60, 0.8, 1.0, 0.8, 0.0, new DustOptions(Color.fromRGB(130, 43, 195), 1.6F));
         this.emitParticle(world, Particle.DUST, at.clone().add(0.0, 1.0, 0.0), 60, 0.8, 1.0, 0.8, 0.0, new DustOptions(Color.fromRGB(255, 215, 40), 1.6F));
         this.emitParticle(world, Particle.REVERSE_PORTAL, at.clone().add(0.0, 1.0, 0.0), 80, 0.6, 1.0, 0.6, 0.3);
         this.emitParticle(world, Particle.SQUID_INK, at.clone().add(0.0, 1.0, 0.0), 40, 0.8, 1.0, 0.8, 0.05);
         final DustOptions pink = new DustOptions(Color.fromRGB(130, 43, 195), 1.1F);
         final DustOptions yellow = new DustOptions(Color.fromRGB(255, 215, 40), 1.1F);
         state.task = (new BukkitRunnable() {
            int age = 0;

            public void run() {
               if (TheringssmppluginMod.this.abstracted.get(id) != state || !player.isOnline()) {
                  this.cancel();
               } else if (!player.isDead() && this.age < 400) {
                  Location loc = player.getLocation();
                  loc.setPitch(0.0F);
                  World w = player.getWorld();
                  Location mid = loc.clone().add(0.0, 1.0, 0.0);
                  if (this.age % 2 == 0) {
                     TheringssmppluginMod.this.emitParticle(w, Particle.SQUID_INK, mid, 2, 0.35, 0.8, 0.35, 0.01);
                     TheringssmppluginMod.this.emitParticle(w, Particle.DUST, mid, 2, 0.4, 0.9, 0.4, 0.0, pink);
                     TheringssmppluginMod.this.emitParticle(w, Particle.DUST, mid, 2, 0.4, 0.9, 0.4, 0.0, yellow);
                  }

                  if (this.age % 6 == 0) {
                     TheringssmppluginMod.this.emitParticle(w, Particle.REVERSE_PORTAL, mid, 6, 0.3, 0.8, 0.3, 0.15);
                  }

                  if (this.age % 10 == 0) {
                     long now = System.currentTimeMillis();
                     StringBuilder bar = new StringBuilder("ABSTRACTION " + (400 - this.age) / 20 + "s  ");

                     for (int i = 0; i < 3; i++) {
                        long left = state.readyAt[i] - now;
                        bar.append('[').append(i + 1).append("] ").append(left > 0L ? String.format("%.0fs", left / 1000.0) : "ready").append("  ");
                     }

                     player.sendActionBar(Component.text(bar.toString().trim(), NamedTextColor.LIGHT_PURPLE));
                  }

                  this.age++;
               } else {
                  TheringssmppluginMod.this.endAbstraction(player, !player.isDead());
                  this.cancel();
               }
            }
         }).runTaskTimer(this, 1L, 1L);
         this.msg(player, "You are Abstracted!", NamedTextColor.DARK_PURPLE);
         return true;
      }
   }

   private void abstractionStats(Player player, boolean on) {
      this.setModifier(player, Attribute.ATTACK_DAMAGE, new NamespacedKey(this, "abstraction_damage"), 7.0, on);
      this.setModifier(player, Attribute.ARMOR, new NamespacedKey(this, "abstraction_armor"), 8.0, on);
      this.setModifier(player, Attribute.KNOCKBACK_RESISTANCE, new NamespacedKey(this, "abstraction_kb"), 0.5, on);
      this.setModifier(player, Attribute.MOVEMENT_SPEED, new NamespacedKey(this, "abstraction_speed"), 0.02, on);
   }

   private void endAbstraction(Player player, boolean restoreItems) {
      TheringssmppluginMod.Abstraction state = this.abstracted.remove(player.getUniqueId());
      if (state != null) {
         if (state.task != null) {
            state.task.cancel();
         }

         Location at = player.getLocation();
         player.removePotionEffect(PotionEffectType.INVISIBILITY);
         this.abstractionStats(player, false);
         if (restoreItems) {
            this.restoreStash(player);
            World world = player.getWorld();
            world.playSound(at, Sound.ENTITY_ENDERMAN_TELEPORT, 1.2F, 0.5F);
            world.playSound(at, Sound.BLOCK_BEACON_DEACTIVATE, 1.2F, 0.6F);
            this.emitParticle(world, Particle.REVERSE_PORTAL, at.clone().add(0.0, 1.0, 0.0), 60, 0.5, 0.9, 0.5, 0.3);
            this.emitParticle(world, Particle.SQUID_INK, at.clone().add(0.0, 1.0, 0.0), 30, 0.6, 0.9, 0.6, 0.05);
            player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 60, 0, true, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 0, true, true, true));
            this.msg(player, "Abstraction fades...", NamedTextColor.GRAY);
         }
      }
   }

   private boolean restoreStash(Player player) {
      byte[] bytes = (byte[])player.getPersistentDataContainer().get(this.abstractStashKey(), PersistentDataType.BYTE_ARRAY);
      if (bytes == null) {
         return false;
      } else {
         PlayerInventory inv = player.getInventory();
         inv.clear();
         inv.setContents(Arrays.copyOf(ItemStack.deserializeItemsFromBytes(bytes), inv.getContents().length));
         player.getPersistentDataContainer().remove(this.abstractStashKey());
         return true;
      }
   }

   private void restoreStuckAbstraction(Player player) {
      if (!this.abstracted.containsKey(player.getUniqueId())) {
         if (this.restoreStash(player)) {
            player.removePotionEffect(PotionEffectType.INVISIBILITY);
            this.abstractionStats(player, false);
            this.msg(player, "Your items were returned.", NamedTextColor.GRAY);
         }
      }
   }

   private void cleanupPomni(Player player) {
      this.removeDoor(this.pendingExit.remove(player.getUniqueId()));
      this.endAbstraction(player, true);
   }

   private void monsterAbility(Player player, int slot) {
      TheringssmppluginMod.Abstraction state = this.abstracted.get(player.getUniqueId());
      if (state != null) {
         if (slot >= 1 && slot <= 3) {
            long now = System.currentTimeMillis();
            long left = state.readyAt[slot - 1] - now;
            if (left > 0L) {
               this.msg(player, String.format("%s recharging (%.1fs)", MONSTER_NAMES[slot - 1], left / 1000.0), NamedTextColor.RED);
            } else {
               boolean used = switch (slot) {
                  case 1 -> this.monsterPounce(player);
                  case 2 -> this.monsterScreech(player);
                  default -> this.monsterGlitchStep(player);
               };
               if (used) {
                  state.readyAt[slot - 1] = now + this.cd(player, MONSTER_COOLDOWN_MS[slot - 1]);
               }
            }
         } else {
            this.msg(player, "The Abstracted only has abilities 1-3.", NamedTextColor.RED);
         }
      }
   }

   private boolean monsterPounce(Player player) {
      World world = player.getWorld();
      Vector dir = player.getEyeLocation().getDirection().normalize();
      Vector vel = dir.clone().multiply(1.5);
      vel.setY(Math.max(0.35, dir.getY() * 1.2 + 0.3));
      player.setVelocity(vel);
      world.playSound(player.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 1.2F, 1.1F);
      Set<UUID> hit = new HashSet<>();
      DustOptions pink = new DustOptions(Color.fromRGB(130, 43, 195), 1.3F);
      this.timed(1, 14, age -> {
         if (player.isOnline() && !player.isDead() && this.isAbstracted(player)) {
            Location c = player.getLocation().add(0.0, 1.0, 0.0);
            this.emitParticle(world, Particle.SQUID_INK, c, 4, 0.5, 0.5, 0.5, 0.02);
            this.emitParticle(world, Particle.DUST, c, 3, 0.5, 0.5, 0.5, 0.0, pink);

            for (LivingEntity target : world.getNearbyLivingEntities(c, 1.8)) {
               if (this.isEnemy(player, target) && hit.add(target.getUniqueId())) {
                  RingDamage.hint("Pounce");
                  this.abilityDamage(player, target, 8.0);
                  target.setVelocity(dir.clone().multiply(0.9).setY(0.4));
                  this.emitParticle(world, Particle.SWEEP_ATTACK, target.getLocation().add(0.0, 1.0, 0.0), 3, 0.4, 0.4, 0.4, 0.0);
                  world.playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.3F, 0.6F);
               }
            }

            return true;
         } else {
            return false;
         }
      });
      return true;
   }

   private boolean monsterScreech(Player player) {
      World world = player.getWorld();
      Location center = player.getLocation();
      double radius = 9.0;

      for (LivingEntity target : this.enemiesNear(player, center, 9.0)) {
         RingDamage.hint("Screech");
         this.abilityDamage(player, target, 4.0);
         target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 80, 0, true, true, true));
         target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 1, true, true, true));
         Vector away = target.getLocation().toVector().subtract(center.toVector()).setY(0);
         if (away.lengthSquared() < 0.01) {
            away = new Vector(0, 0, 1);
         }

         target.setVelocity(away.normalize().multiply(1.1).setY(0.35));
         if (target instanceof Player victim) {
            victim.sendActionBar(Component.text("The Abstracted screams...", NamedTextColor.DARK_PURPLE));
         }
      }

      this.shockRing(center, 9.0, Color.fromRGB(130, 43, 195));
      this.later(() -> this.shockRing(center, 6.3, Color.fromRGB(255, 215, 40)), 3L);
      this.emitParticle(world, Particle.EXPLOSION, center.clone().add(0.0, 1.5, 0.0), 1, 0.0, 0.0, 0.0, 0.0);
      world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.6F, 0.8F);
      world.playSound(center, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.4F, 1.4F);
      return true;
   }

   private boolean monsterGlitchStep(Player player) {
      World world = player.getWorld();
      Location eye = player.getEyeLocation();
      Location from = player.getLocation();
      LivingEntity victim = null;
      RayTraceResult hit = world.rayTrace(eye, eye.getDirection(), 25.0, FluidCollisionMode.NEVER, true, 0.6, e -> this.isEnemy(player, e));
      Location dest;
      if (hit != null && hit.getHitEntity() instanceof LivingEntity living) {
         victim = living;
         Vector behind = living.getLocation().getDirection().setY(0);
         if (behind.lengthSquared() < 0.01) {
            behind = eye.getDirection().setY(0);
         }

         dest = living.getLocation().add(behind.normalize().multiply(-1.3));
         dest.setDirection(living.getLocation().toVector().subtract(dest.toVector()));
      } else {
         RayTraceResult wall = world.rayTraceBlocks(eye, eye.getDirection(), 12.0, FluidCollisionMode.NEVER, true);
         double dist = wall == null ? 12.0 : Math.max(0.0, wall.getHitPosition().distance(eye.toVector()) - 1.0);
         dest = from.clone().add(eye.getDirection().multiply(dist));
         dest.setYaw(from.getYaw());
         dest.setPitch(from.getPitch());
      }

      for (int i = 0; i < 2 && !dest.getBlock().isPassable(); i++) {
         dest.add(0.0, 1.0, 0.0);
      }

      if (dest.getBlock().isPassable() && dest.clone().add(0.0, 1.0, 0.0).getBlock().isPassable()) {
         DustOptions pink = new DustOptions(Color.fromRGB(130, 43, 195), 1.5F);
         DustOptions yellow = new DustOptions(Color.fromRGB(255, 215, 40), 1.5F);

         for (Location l : new Location[]{from, dest}) {
            this.emitParticle(world, Particle.DUST, l.clone().add(0.0, 1.0, 0.0), 25, 0.5, 0.9, 0.5, 0.0, pink);
            this.emitParticle(world, Particle.DUST, l.clone().add(0.0, 1.0, 0.0), 25, 0.5, 0.9, 0.5, 0.0, yellow);
            this.emitParticle(world, Particle.REVERSE_PORTAL, l.clone().add(0.0, 1.0, 0.0), 30, 0.4, 0.8, 0.4, 0.3);
         }

         world.playSound(from, Sound.ENTITY_ENDERMAN_TELEPORT, 1.2F, 0.4F);
         player.teleport(dest);
         world.playSound(dest, Sound.ENTITY_ENDERMAN_TELEPORT, 1.2F, 0.6F);
         if (victim != null) {
            RingDamage.hint("Glitch Step");
            this.abilityDamage(player, victim, 6.0);
            victim.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 0, true, true, true));
            this.emitParticle(world, Particle.SWEEP_ATTACK, victim.getLocation().add(0.0, 1.0, 0.0), 3, 0.4, 0.4, 0.4, 0.0);
         }

         return true;
      } else {
         this.msg(player, "No room to glitch there.", NamedTextColor.RED);
         return false;
      }
   }

   @EventHandler
   public void onAbstractClick(InventoryClickEvent event) {
      if (event.getWhoClicked() instanceof Player p && this.isAbstracted(p)) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onAbstractDrag(InventoryDragEvent event) {
      if (event.getWhoClicked() instanceof Player p && this.isAbstracted(p)) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onAbstractOpen(InventoryOpenEvent event) {
      if (event.getPlayer() instanceof Player p && this.isAbstracted(p)) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onAbstractDrop(PlayerDropItemEvent event) {
      if (this.isAbstracted(event.getPlayer())) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onAbstractSwap(PlayerSwapHandItemsEvent event) {
      if (this.isAbstracted(event.getPlayer())) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onAbstractPickup(EntityPickupItemEvent event) {
      if (event.getEntity() instanceof Player p && this.isAbstracted(p)) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onAbstractBreak(BlockBreakEvent event) {
      if (this.isAbstracted(event.getPlayer())) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onAbstractPlace(BlockPlaceEvent event) {
      if (this.isAbstracted(event.getPlayer())) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onAbstractEntityUse(PlayerInteractEntityEvent event) {
      if (this.isAbstracted(event.getPlayer())) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onAbstractUse(PlayerInteractEvent event) {
      Player player = event.getPlayer();
      if (this.isAbstracted(player)) {
         if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
            if (event.getHand() == EquipmentSlot.HAND) {
               ItemStack held = player.getInventory().getItemInMainHand();
               if (held.getType() == Material.PHANTOM_MEMBRANE && held.hasItemMeta()) {
                  Integer index = (Integer)held.getItemMeta().getPersistentDataContainer().get(this.abstractItemKey(), PersistentDataType.INTEGER);
                  if (index != null) {
                     this.monsterAbility(player, index + 1);
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onAbstractDeath(PlayerDeathEvent event) {
      Player player = event.getEntity();
      if (this.isAbstracted(player)) {
         byte[] bytes = (byte[])player.getPersistentDataContainer().get(this.abstractStashKey(), PersistentDataType.BYTE_ARRAY);
         ItemStack[] real = bytes == null ? new ItemStack[0] : ItemStack.deserializeItemsFromBytes(bytes);
         this.endAbstraction(player, false);
         event.getDrops().clear();
         if (event.getKeepInventory()) {
            PlayerInventory inv = player.getInventory();
            inv.clear();
            inv.setContents(Arrays.copyOf(real, inv.getContents().length));
         } else {
            for (ItemStack item : real) {
               if (item != null && !item.getType().isAir()) {
                  event.getDrops().add(item);
               }
            }
         }

         player.getPersistentDataContainer().remove(this.abstractStashKey());
      }
   }

   private void putInInventory(Player player, ItemStack item) {
      for (ItemStack leftover : player.getInventory().addItem(new ItemStack[]{item}).values()) {
         player.getWorld().dropItemNaturally(player.getLocation(), leftover);
      }
   }

   private static long packPos(int x, int y, int z) {
      return (long)(x & 67108863) << 38 | (long)(z & 67108863) << 12 | y & 4095;
   }

   private static long cellKey(int cx, int cz) {
      return (long)cx << 32 | cz & 4294967295L;
   }

   private LivingEntity aimedEnemy(Player player, double range) {
      Location eye = player.getEyeLocation();
      Vector look = eye.getDirection().normalize();
      LivingEntity best = null;
      double bestScore = Double.MAX_VALUE;

      for (LivingEntity e : this.enemiesNear(player, player.getLocation(), range)) {
         if (!e.isDead() && !(e instanceof ArmorStand)) {
            Vector to = e.getEyeLocation().toVector().subtract(eye.toVector());
            double dist = to.length();
            if (!(dist < 0.5)) {
               double angle = Math.acos(Math.max(-1.0, Math.min(1.0, look.dot(to.clone().multiply(1.0 / dist)))));
               if (!(angle > Math.toRadians(35.0))) {
                  double score = angle * 20.0 + dist;
                  if (score < bestScore) {
                     bestScore = score;
                     best = e;
                  }
               }
            }
         }
      }

      return best;
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPsychicHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player p) {
         UUID mark = this.psychicMarks.get(p.getUniqueId());
         if (mark != null && mark.equals(event.getEntity().getUniqueId())) {
            AttributeInstance max = p.getAttribute(Attribute.MAX_HEALTH);
            if (max != null && !p.isDead()) {
               p.setHealth(Math.min(max.getValue(), p.getHealth() + 1.0));
            }

            this.emitParticle(p.getWorld(), Particle.HEART, p.getLocation().add(0.0, 2.0, 0.0), 2, 0.3, 0.2, 0.3, 0.0);
         }
      }
   }

   private void fireBurst(Location at) {
      World w = at.getWorld();
      this.emitParticle(w, Particle.FLAME, at, 30, 0.4, 0.8, 0.4, 0.05);
      this.emitParticle(w, Particle.SMALL_FLAME, at, 20, 0.5, 0.9, 0.5, 0.03);
      this.emitParticle(w, Particle.LAVA, at, 8, 0.4, 0.7, 0.4, 0.0);
      this.emitParticle(w, Particle.SMOKE, at, 10, 0.4, 0.8, 0.4, 0.02);
   }

   private void staticBurst(Location at) {
      World w = at.getWorld();
      Color[] shades = new Color[]{Color.fromRGB(245, 245, 245), Color.fromRGB(180, 180, 180), Color.fromRGB(90, 90, 90), Color.fromRGB(10, 10, 10)};

      for (int i = 0; i < 45; i++) {
         Location spot = at.clone().add((RANDOM.nextDouble() - 0.5) * 1.3, RANDOM.nextDouble() * 2.0 - 0.9, (RANDOM.nextDouble() - 0.5) * 1.3);
         this.emitParticle(
            w, Particle.DUST, spot, 1, 0.0, 0.0, 0.0, 0.0, new DustOptions(shades[RANDOM.nextInt(shades.length)], 1.1F + RANDOM.nextFloat() * 0.5F)
         );
      }

      this.emitParticle(w, Particle.ELECTRIC_SPARK, at, 12, 0.4, 0.8, 0.4, 0.05);
   }

   private BlockDisplay doorBlock(Location at, Material mat, boolean eastWest) {
      Vector3f scale = eastWest ? new Vector3f(0.5F, 1.0F, 1.0F) : new Vector3f(1.0F, 1.0F, 0.5F);
      Vector3f shift = eastWest ? new Vector3f(-0.25F, 0.0F, -0.5F) : new Vector3f(-0.5F, 0.0F, -0.25F);
      BlockDisplay display = (BlockDisplay)at.getWorld().spawn(at, BlockDisplay.class, d -> {
         d.setBlock(mat.createBlockData());
         d.setPersistent(false);
         d.setTeleportDuration(5);
         d.setTransformation(new Transformation(shift, new Quaternionf(), scale, new Quaternionf()));
      });
      this.lockdownDisplays.add(display);
      return display;
   }

   private void setScalarModifier(Player player, Attribute attribute, NamespacedKey key, double amount, boolean on) {
      AttributeInstance instance = player.getAttribute(attribute);
      if (instance != null) {
         AttributeModifier existing = null;

         for (AttributeModifier modifier : instance.getModifiers()) {
            if (key.equals(modifier.getKey())) {
               existing = modifier;
               break;
            }
         }

         if (on && existing == null) {
            instance.addTransientModifier(new AttributeModifier(key, amount, Operation.ADD_SCALAR, EquipmentSlotGroup.ANY));
         } else if (!on && existing != null) {
            instance.removeModifier(existing);
         }
      }
   }

   private void cryoSpeed(Player player, boolean ringActive) {
      boolean icy = false;
      if (ringActive) {
         Location l = player.getLocation();
         icy = ICY_GROUND.contains(l.getBlock().getType()) || ICY_GROUND.contains(l.clone().subtract(0.0, 0.2, 0.0).getBlock().getType());
      }

      this.setScalarModifier(player, Attribute.MOVEMENT_SPEED, this.cryoSpeedKey, 0.1, icy);
   }

   private void cryoFreezingEffect(LivingEntity victim, int ticks) {
      victim.setFreezeTicks(victim.getMaxFreezeTicks());
      victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, ticks, 0, true, true, true));
      long until = System.currentTimeMillis() + ticks * 50L;
      this.timed(2, ticks, age -> {
         if (victim.isValid() && !victim.isDead() && System.currentTimeMillis() <= until) {
            victim.setFreezeTicks(victim.getMaxFreezeTicks());
            if (age % 10 == 0) {
               this.emitParticle(victim.getWorld(), Particle.SNOWFLAKE, victim.getLocation().add(0.0, 1.0, 0.0), 6, 0.4, 0.6, 0.4, 0.01);
            }

            return true;
         } else {
            return false;
         }
      });
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onCryoHit(EntityDamageByEntityEvent event) {
      if (!this.inAbilityDamage && event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
         if (this.activeRings(attacker).contains(TheringssmppluginMod.Ring.CRYO) && !this.isFriend(attacker, victim)) {
            if (this.rollProc(attacker, "cryo", 0.05)) {
               this.cryoFreezingEffect(victim, (int)Math.round(this.ringParam(TheringssmppluginMod.Ring.CRYO, "freezeSeconds", 4.0) * 20.0));
               this.emitParticle(victim.getWorld(), Particle.SNOWFLAKE, victim.getLocation().add(0.0, 1.0, 0.0), 25, 0.4, 0.6, 0.4, 0.02);
               victim.getWorld().playSound(victim.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.8F, 1.4F);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onCryoSlowness(EntityPotionEffectEvent event) {
      if (!this.cryoReapplying && event.getEntity() instanceof Player player && event.getNewEffect() != null) {
         PotionEffect incoming = event.getNewEffect();
         if (incoming.getType() == PotionEffectType.SLOWNESS && this.activeRings(player).contains(TheringssmppluginMod.Ring.CRYO)) {
            if (event.getAction() == org.bukkit.event.entity.EntityPotionEffectEvent.Action.ADDED
               || event.getAction() == org.bukkit.event.entity.EntityPotionEffectEvent.Action.CHANGED) {
               event.setCancelled(true);
               PotionEffect weaker = incoming.getAmplifier() > 0
                  ? new PotionEffect(
                     PotionEffectType.SLOWNESS,
                     incoming.getDuration(),
                     incoming.getAmplifier() - 1,
                     incoming.isAmbient(),
                     incoming.hasParticles(),
                     incoming.hasIcon()
                  )
                  : new PotionEffect(
                     PotionEffectType.SLOWNESS, Math.max(10, incoming.getDuration() / 2), 0, incoming.isAmbient(), incoming.hasParticles(), incoming.hasIcon()
                  );
               this.cryoReapplying = true;

               try {
                  player.addPotionEffect(weaker);
               } finally {
                  this.cryoReapplying = false;
               }
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onCryoFreezeDamage(EntityDamageEvent event) {
      if (event.getCause() == DamageCause.FREEZE
         && event.getEntity() instanceof Player player
         && this.activeRings(player).contains(TheringssmppluginMod.Ring.CRYO)) {
         event.setCancelled(true);
      }
   }

   private boolean cmdFrost(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         UUID id = player.getUniqueId();
         long now = System.currentTimeMillis();
         if (!this.activeRings(player).contains(TheringssmppluginMod.Ring.CRYO)) {
            this.msg(player, "You need an active Cryo Ring.", NamedTextColor.RED);
            return true;
         } else if (this.frozen.containsKey(id)) {
            this.msg(player, "You can't use that while frozen!", NamedTextColor.RED);
            return true;
         } else if (this.frostUntil.getOrDefault(id, 0L) > now) {
            this.msg(player, "Frost Walker is already active", NamedTextColor.BLUE);
            return true;
         } else {
            long left = this.frostReadyAt.getOrDefault(id, 0L) - now;
            if (left > 0L) {
               this.msg(player, String.format("Frost Walker recharging (%.1fs)", left / 1000.0), NamedTextColor.RED);
               return true;
            } else {
               long expiry = now + 30000L;
               this.frostUntil.put(id, expiry);
               this.frostReadyAt.put(id, expiry + this.cd(player, 10000L));
               this.emitParticle(player.getWorld(), Particle.SNOWFLAKE, player.getLocation().add(0.0, 0.2, 0.0), 30, 0.5, 0.1, 0.5, 0.03);
               player.getWorld().playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.8F, 1.6F);
               this.msg(player, "Frost Walker on for 30 seconds", NamedTextColor.BLUE);
               this.later(() -> {
                  Long current = this.frostUntil.get(id);
                  if (current != null && current == expiry) {
                     this.frostUntil.remove(id);
                     if (player.isOnline()) {
                        this.msg(player, "Frost Walker faded", NamedTextColor.GRAY);
                     }
                  }
               }, 600L);
               return true;
            }
         }
      } else {
         sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
         return true;
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onFrostWalk(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      Location to = event.getTo();
      if (to != null) {
         Long until = this.frostUntil.get(player.getUniqueId());
         if (until != null && until >= System.currentTimeMillis()) {
            Location from = event.getFrom();
            if (from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ()) {
               if (!player.isFlying() && this.activeRings(player).contains(TheringssmppluginMod.Ring.CRYO)) {
                  Block under = to.getBlock().getRelative(0, -1, 0);

                  for (int dx = -3; dx <= 3; dx++) {
                     for (int dz = -3; dz <= 3; dz++) {
                        if (dx * dx + dz * dz <= 8) {
                           Block b = under.getRelative(dx, 0, dz);
                           if (b.getType() == Material.WATER
                              && b.getBlockData() instanceof Levelled level
                              && level.getLevel() == 0
                              && b.getRelative(BlockFace.UP).getType().isAir()) {
                              b.setType(Material.FROSTED_ICE, false);
                              this.later(() -> {
                                 if (b.getType() == Material.FROSTED_ICE) {
                                    b.setType(Material.WATER);
                                 }
                              }, 70L + RANDOM.nextInt(50));
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void removeIce(BlockDisplay display) {
      this.iceDisplays.remove(display);
      if (display.isValid()) {
         display.remove();
      }
   }

   private boolean abilityFrostPrison(Player player) {
      Location eye = player.getEyeLocation();
      LivingEntity target = null;
      RayTraceResult result = player.getWorld().rayTraceEntities(eye, eye.getDirection(), 30.0, 1.0, e -> this.isEnemy(player, e));
      if (result != null && result.getHitEntity() instanceof LivingEntity living) {
         target = living;
      }

      if (target == null) {
         List<LivingEntity> near = this.targetsAround(player, this.aimPoint(player, 30.0), 4.0, 1);
         if (!near.isEmpty()) {
            target = near.get(0);
         }
      }

      if (target == null) {
         this.msg(player, "No enemy there.", NamedTextColor.RED);
         return false;
      } else {
         LivingEntity victim = target;
         Location base = victim.getLocation().clone();
         double w = Math.max(1.3, victim.getWidth() + 0.7);
         double h = victim.getHeight() + 0.5;
         int frostTicks = (int)Math.round(this.param(TheringssmppluginMod.Ability.FROST_PRISON, "seconds", 5.0) * 20.0);
         this.freeze(victim, frostTicks, TheringssmppluginMod.Ring.CRYO.dust, true);
         BlockDisplay shell = (BlockDisplay)base.getWorld()
            .spawn(
               base,
               BlockDisplay.class,
               d -> {
                  d.setBlock(Material.ICE.createBlockData());
                  d.setPersistent(false);
                  d.setTransformation(
                     new Transformation(
                        new Vector3f((float)(-w / 2.0), -0.1F, (float)(-w / 2.0)),
                        new Quaternionf(),
                        new Vector3f((float)w, (float)h, (float)w),
                        new Quaternionf()
                     )
                  );
               }
            );
         this.iceDisplays.add(shell);
         base.getWorld().playSound(base, Sound.BLOCK_GLASS_BREAK, 1.2F, 0.5F);
         base.getWorld().playSound(base, Sound.ENTITY_PLAYER_HURT_FREEZE, 1.2F, 0.7F);
         this.emitParticle(base.getWorld(), Particle.SNOWFLAKE, base.clone().add(0.0, 1.0, 0.0), 40, 0.5, 0.8, 0.5, 0.05);
         this.timed(2, frostTicks, age -> {
            if (victim.isValid() && !victim.isDead() && this.frozen.containsKey(victim.getUniqueId())) {
               if (age % 10 == 0) {
                  this.emitParticle(base.getWorld(), Particle.SNOWFLAKE, base.clone().add(0.0, 1.0, 0.0), 6, 0.5, 0.8, 0.5, 0.01);
               }

               return true;
            } else {
               this.removeIce(shell);
               return false;
            }
         });
         this.later(() -> {
            if (shell.isValid()) {
               base.getWorld().playSound(base, Sound.BLOCK_GLASS_BREAK, 1.5F, 0.8F);
               this.emitParticle(base.getWorld(), Particle.SNOWFLAKE, base.clone().add(0.0, 1.0, 0.0), 50, 0.6, 0.9, 0.6, 0.1);
            }

            this.removeIce(shell);
         }, frostTicks);
         this.msg(player, "Frost Prison!", NamedTextColor.BLUE);
         return true;
      }
   }

   private boolean abilityIceWalk(Player player) {
      UUID id = player.getUniqueId();
      if (this.iceWalkers.contains(id)) {
         this.msg(player, "Ice Walk is already active", NamedTextColor.RED);
         return false;
      } else {
         this.iceWalkers.add(id);
         World world = player.getWorld();
         long expiry = System.currentTimeMillis() + 30000L;
         this.frostUntil.put(id, expiry);
         boolean couldFly = player.getAllowFlight();
         float oldFlySpeed = player.getFlySpeed();
         if (player.getGameMode() != GameMode.SPECTATOR) {
            player.setAllowFlight(true);
            player.setFlySpeed((float)this.param(TheringssmppluginMod.Ability.ICE_WALK, "flySpeed", 0.14));
         }

         List<Object[]> trail = new ArrayList<>();
         boolean[] wasSneaking = new boolean[]{false};
         BlockData iceData = Material.BLUE_ICE.createBlockData();
         world.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.2F, 1.6F);
         world.playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT_FREEZE, 1.2F, 1.2F);
         this.timed(
            2,
            600,
            age -> {
               boolean cancelled = this.iceWalkCancel.remove(id);
               boolean over = cancelled || !player.isOnline() || player.isDead() || age >= 598 || !player.getWorld().equals(world);
               Iterator<Object[]> it = trail.iterator();

               while (it.hasNext()) {
                  Object[] entry = it.next();
                  if (over || age >= (Integer)entry[2]) {
                     Block b = (Block)entry[0];
                     if (b.getType() == Material.BLUE_ICE) {
                        b.setBlockData((BlockData)entry[1], false);
                     }

                     it.remove();
                  }
               }

               if (over) {
                  this.iceWalkers.remove(id);
                  this.frostUntil.remove(id);
                  if (player.isOnline()) {
                     player.setFlySpeed(oldFlySpeed);
                     if (!couldFly
                        && player.getGameMode() != GameMode.CREATIVE
                        && player.getGameMode() != GameMode.SPECTATOR
                        && !this.activeRings(player).contains(TheringssmppluginMod.Ring.CYCLONE)) {
                        player.setFlying(false);
                        player.setAllowFlight(false);
                     }

                     this.msg(player, cancelled ? "Ice Walk cancelled" : "Ice Walk faded", NamedTextColor.GRAY);
                  }

                  return false;
               } else {
                  Entity vehicle = player.getVehicle();
                  boolean boating = vehicle instanceof Boat;
                  int reach = boating ? 2 : 1;
                  Location at = boating ? vehicle.getLocation() : player.getLocation();
                  int supportLayer = (int)Math.floor(at.getY() + 0.001) - 1;
                  if (boating && world.getBlockAt(at.getBlockX(), at.getBlockY(), at.getBlockZ()).getType() == Material.WATER) {
                     supportLayer = at.getBlockY();
                  }

                  int support = supportLayer;
                  boolean sneaking = player.isSneaking() && !boating;
                  boolean sneakPressed = sneaking && !wasSneaking[0];
                  wasSneaking[0] = sneaking;
                  if (sneaking && player.isFlying()) {
                     Iterator<Object[]> itx = trail.iterator();

                     while (itx.hasNext()) {
                        Object[] entry = itx.next();
                        Block b = (Block)entry[0];
                        if (Math.abs(b.getX() - at.getBlockX()) <= 1
                           && Math.abs(b.getZ() - at.getBlockZ()) <= 1
                           && b.getY() <= support
                           && b.getY() >= support - 2) {
                           if (b.getType() == Material.BLUE_ICE) {
                              b.setBlockData((BlockData)entry[1], false);
                              this.emitParticle(world, Particle.SNOWFLAKE, b.getLocation().add(0.5, 0.9, 0.5), 3, 0.3, 0.1, 0.3, 0.02);
                           }

                           itx.remove();
                        }
                     }
                  } else if (sneakPressed) {
                     Iterator<Object[]> itx = trail.iterator();

                     while (itx.hasNext()) {
                        Object[] entry = itx.next();
                        Block b = (Block)entry[0];
                        if (b.getY() == support && Math.abs(b.getX() - at.getBlockX()) <= reach && Math.abs(b.getZ() - at.getBlockZ()) <= reach) {
                           if (b.getType() == Material.BLUE_ICE) {
                              b.setBlockData((BlockData)entry[1], false);
                              this.emitParticle(world, Particle.SNOWFLAKE, b.getLocation().add(0.5, 0.9, 0.5), 3, 0.3, 0.1, 0.3, 0.02);
                           }

                           itx.remove();
                        }
                     }

                     for (int dx = -reach; dx <= reach; dx++) {
                        for (int dz = -reach; dz <= reach; dz++) {
                           Block lower = world.getBlockAt(at.getBlockX() + dx, support - 1, at.getBlockZ() + dz);
                           Material lm = lower.getType();
                           if (lm.isAir() || lm == Material.WATER || lm == Material.SNOW || lm == Material.SHORT_GRASS) {
                              trail.add(new Object[]{lower, lower.getBlockData(), age + 60});
                              lower.setBlockData(iceData, false);
                           }
                        }
                     }

                     world.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.6F, 1.4F);
                  } else {
                     for (int dx = -reach; dx <= reach; dx++) {
                        for (int dzx = -reach; dzx <= reach; dzx++) {
                           Block b = world.getBlockAt(at.getBlockX() + dx, support, at.getBlockZ() + dzx);
                           Material m = b.getType();
                           if (m == Material.BLUE_ICE) {
                              for (Object[] entry : trail) {
                                 if (entry[0].equals(b)) {
                                    entry[2] = age + 60;
                                 }
                              }
                           } else {
                              boolean replaceable = m.isAir() || m == Material.WATER || m == Material.SNOW || m == Material.SHORT_GRASS;
                              if (replaceable) {
                                 trail.add(new Object[]{b, b.getBlockData(), age + 60});
                                 b.setBlockData(iceData, false);
                              }
                           }
                        }
                     }
                  }

                  this.emitParticle(world, Particle.SNOWFLAKE, at.clone().add(0.0, 0.1, 0.0), 12, 0.6, 0.1, 0.6, 0.02);
                  return true;
               }
            }
         );
         this.msg(
            player,
            "Ice Walk! Ice forms under you for 30s. Jump to climb it, double-tap jump to fly, sneak to step down one block, cast again to cancel",
            NamedTextColor.BLUE
         );
         return true;
      }
   }

   private void spawnIceSpike(Location floor, double height, List<Location> spikes, List<BlockDisplay> parts) {
      World world = floor.getWorld();
      spikes.add(floor.clone());
      double[] widths = new double[]{1.0, 0.65, 0.3};
      double[] shares = new double[]{0.45, 0.35, 0.2};
      Material[] mats = new Material[]{Material.BLUE_ICE, Material.PACKED_ICE, Material.ICE};
      double y = 0.0;

      for (int i = 0; i < 3; i++) {
         double w = widths[i];
         double yOff = y;
         double h = height * shares[i];
         BlockData data = mats[i].createBlockData();
         BlockDisplay d = (BlockDisplay)world.spawn(
            floor,
            BlockDisplay.class,
            bd -> {
               bd.setViewRange(0.4F);
               bd.setBlock(data);
               bd.setPersistent(false);
               bd.setInterpolationDuration(6);
               bd.setTransformation(
                  new Transformation(
                     new Vector3f((float)(-w / 2.0), 0.0F, (float)(-w / 2.0)), new Quaternionf(), new Vector3f((float)w, 0.01F, (float)w), new Quaternionf()
                  )
               );
            }
         );
         this.iceDisplays.add(d);
         parts.add(d);
         this.later(
            () -> {
               if (d.isValid()) {
                  d.setInterpolationDelay(0);
                  d.setInterpolationDuration(6);
                  d.setTransformation(
                     new Transformation(
                        new Vector3f((float)(-w / 2.0), (float)yOff, (float)(-w / 2.0)),
                        new Quaternionf(),
                        new Vector3f((float)w, (float)h, (float)w),
                        new Quaternionf()
                     )
                  );
               }
            },
            1L
         );
         y += h;
      }

      this.emitParticle(world, Particle.SNOWFLAKE, floor.clone().add(0.0, 0.5, 0.0), 20, 0.4, 0.3, 0.4, 0.1);
      world.playSound(floor, Sound.BLOCK_GLASS_BREAK, 0.8F, 0.6F);
   }

   private void iceCluster(Location around, List<Location> spikes, List<BlockDisplay> parts) {
      Location floor = this.groundAt(around);
      this.spawnIceSpike(floor, 3.4, spikes, parts);

      for (int i = 0; i < 4; i++) {
         double a = i * Math.PI / 2.0 + 0.6;
         Location p = this.groundAt(floor.clone().add(Math.cos(a) * 1.3, 0.5, Math.sin(a) * 1.3));
         this.spawnIceSpike(p, 2.2 + RANDOM.nextDouble(), spikes, parts);
      }
   }

   private boolean iceAgeVisualOnly() {
      return this.param(TheringssmppluginMod.Ability.ICE_AGE, "visualOnly", 1.0) >= 1.0;
   }

   private static String chunkKeyOf(Block block) {
      return block.getWorld().getUID() + ":" + (block.getX() >> 4) + ":" + (block.getZ() >> 4);
   }

   private void sendFrost(Block block, BlockData shown) {
      Location at = block.getLocation();

      for (Player viewer : block.getWorld().getPlayers()) {
         Location v = viewer.getLocation();
         if (Math.abs(v.getX() - at.getX()) <= 192.0 && Math.abs(v.getZ() - at.getZ()) <= 192.0) {
            viewer.sendBlockChange(at, shown);
         }
      }
   }

   private void revertSnowEdit(Block block, TheringssmppluginMod.SnowEdit edit) {
      this.frostSpecs.remove(block);
      ItemDisplay frostDisplay = this.frostDisplays.remove(block);
      if (frostDisplay != null) {
         frostDisplay.remove();
      }

      if (edit.visual()) {
         String key = chunkKeyOf(block);
         Map<Block, TheringssmppluginMod.SnowEdit> inChunk = this.visualFrost.get(key);
         if (inChunk != null) {
            inChunk.remove(block);
            if (inChunk.isEmpty()) {
               this.visualFrost.remove(key);
            }
         }

         if (block.getBlockData().equals(edit.original())) {
            this.sendFrost(block, edit.original());
         }
      } else if (block.getType() == edit.placed()) {
         block.setBlockData(edit.original(), false);
      }
   }

   @EventHandler
   public void onFrostChunkLoad(PlayerChunkLoadEvent event) {
      if (!this.visualFrost.isEmpty()) {
         String key = event.getChunk().getWorld().getUID() + ":" + event.getChunk().getX() + ":" + event.getChunk().getZ();
         if (this.visualFrost.containsKey(key)) {
            Player viewer = event.getPlayer();
            this.later(() -> {
               Map<Block, TheringssmppluginMod.SnowEdit> inChunk = this.visualFrost.get(key);
               if (inChunk != null && viewer.isOnline()) {
                  Iterator<Entry<Block, TheringssmppluginMod.SnowEdit>> it = inChunk.entrySet().iterator();

                  while (it.hasNext()) {
                     Entry<Block, TheringssmppluginMod.SnowEdit> entry = it.next();
                     TheringssmppluginMod.SnowEdit edit = entry.getValue();
                     if (!entry.getKey().getBlockData().equals(edit.original())) {
                        it.remove();
                        this.iceAgeSnow.remove(entry.getKey());
                     } else {
                        viewer.sendBlockChange(entry.getKey().getLocation(), edit.shown());
                        TheringssmppluginMod.FrostSpec spec = this.frostSpecs.get(entry.getKey());
                        ItemDisplay shownModel = this.frostDisplays.get(entry.getKey());
                        if (spec != null && (shownModel == null || !shownModel.isValid())) {
                           this.spawnFrostDisplay(entry.getKey(), spec);
                        }
                     }
                  }
               }
            }, 2L);
         }
      }
   }

   private void snowPlace(Block block, BlockData placed, Map<Block, TheringssmppluginMod.SnowEdit> own) {
      boolean visual = this.iceAgeVisualOnly();
      TheringssmppluginMod.SnowEdit edit = new TheringssmppluginMod.SnowEdit(block.getBlockData(), placed.getMaterial(), visual, placed);
      own.put(block, edit);
      this.iceAgeSnow.put(block, edit);
      if (visual) {
         this.visualFrost.computeIfAbsent(chunkKeyOf(block), k -> new HashMap<>()).put(block, edit);
         this.sendFrost(block, placed);
      } else {
         block.setBlockData(placed, false);
      }
   }

   private void snowPlace(Block block, Material placed, Map<Block, TheringssmppluginMod.SnowEdit> own) {
      this.snowPlace(block, placed.createBlockData(), own);
   }

   private TheringssmppluginMod.FrostSpec frostSpecFor(Block block) {
      Material m = block.getType();
      if (!FROST_BLOCKS.contains(m)) {
         return null;
      } else {
         boolean exposed = false;

         for (BlockFace face : new BlockFace[]{BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST}) {
            if (!block.getRelative(face).getType().isOccluding()) {
               exposed = true;
               break;
            }
         }

         if (!exposed) {
            return null;
         } else {
            Block above = block.getRelative(BlockFace.UP);
            boolean snowTop = above.isPassable() && !above.isLiquid();
            Axis axis = block.getBlockData() instanceof Orientable orientable ? orientable.getAxis() : Axis.Y;
            return new TheringssmppluginMod.FrostSpec("frost_" + m.name().toLowerCase(Locale.ROOT) + (snowTop ? "_snow" : ""), axis);
         }
      }
   }

   private void spawnFrostDisplay(Block block, TheringssmppluginMod.FrostSpec spec) {
      ItemStack item = new ItemStack(Material.NETHER_STAR);
      ItemMeta meta = item.getItemMeta();
      meta.setItemModel(new NamespacedKey("theringssmp", spec.model()));
      item.setItemMeta(meta);
      Quaternionf rotation = new Quaternionf();
      if (spec.axis() == Axis.X) {
         rotation.rotateZ((float)Math.toRadians(90.0));
      } else if (spec.axis() == Axis.Z) {
         rotation.rotateX((float)Math.toRadians(90.0));
      }

      ItemDisplay display = (ItemDisplay)block.getWorld().spawn(block.getLocation().add(0.5, 0.5, 0.5), ItemDisplay.class, d -> {
         d.setViewRange(0.4F);
         d.setItemStack(item);
         d.setItemDisplayTransform(ItemDisplayTransform.NONE);
         d.setPersistent(false);
         d.setTransformation(new Transformation(new Vector3f(), rotation, new Vector3f(1.002F, 1.002F, 1.002F), new Quaternionf()));
      });
      this.frostDisplays.put(block, display);
   }

   private void frostPlace(Block block, TheringssmppluginMod.FrostSpec spec, Map<Block, TheringssmppluginMod.SnowEdit> own) {
      BlockData barrier = Material.BARRIER.createBlockData();
      TheringssmppluginMod.SnowEdit edit = new TheringssmppluginMod.SnowEdit(block.getBlockData(), Material.BARRIER, true, barrier);
      own.put(block, edit);
      this.iceAgeSnow.put(block, edit);
      this.visualFrost.computeIfAbsent(chunkKeyOf(block), k -> new HashMap<>()).put(block, edit);
      this.frostSpecs.put(block, spec);
      this.sendFrost(block, barrier);
      this.spawnFrostDisplay(block, spec);
   }

   private void dropFrost(Block block) {
      this.frostSpecs.remove(block);
      ItemDisplay display = this.frostDisplays.remove(block);
      if (display != null) {
         display.remove();
      }

      if (this.iceAgeSnow.remove(block) != null) {
         Map<Block, TheringssmppluginMod.SnowEdit> inChunk = this.visualFrost.get(chunkKeyOf(block));
         if (inChunk != null) {
            inChunk.remove(block);
         }
      }
   }

   private void dropFrostAll(Collection<Block> blocks) {
      if (!this.frostSpecs.isEmpty()) {
         for (Block block : blocks) {
            if (this.frostSpecs.containsKey(block)) {
               this.dropFrost(block);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onFrostBreak(BlockBreakEvent event) {
      this.dropFrostAll(List.of(event.getBlock()));
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onFrostExplode(EntityExplodeEvent event) {
      this.dropFrostAll(event.blockList());
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onFrostBlockExplode(BlockExplodeEvent event) {
      this.dropFrostAll(event.blockList());
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onFrostBurn(BlockBurnEvent event) {
      this.dropFrostAll(List.of(event.getBlock()));
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onFrostDecay(LeavesDecayEvent event) {
      this.dropFrostAll(List.of(event.getBlock()));
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onFrostPistonPush(BlockPistonExtendEvent event) {
      this.dropFrostAll(event.getBlocks());
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onFrostPistonPull(BlockPistonRetractEvent event) {
      this.dropFrostAll(event.getBlocks());
   }

   private boolean naturalGround(Material m) {
      return Tag.DIRT.isTagged(m)
         || Tag.SAND.isTagged(m)
         || Tag.BASE_STONE_OVERWORLD.isTagged(m)
         || m == Material.GRAVEL
         || m == Material.CLAY
         || m == Material.MUD;
   }

   private void snowColumn(World world, int x, int z, int fromY, Map<Block, TheringssmppluginMod.SnowEdit> own) {
      int minY = Math.max(world.getMinHeight(), fromY - 20);
      int treeMode = this.paramInt(TheringssmppluginMod.Ability.ICE_AGE, "freezeTrees", 2);
      int frostLimit = this.paramInt(TheringssmppluginMod.Ability.ICE_AGE, "frostBlockLimit", 800);

      for (int y = fromY; y >= minY; y--) {
         Block b = world.getBlockAt(x, y, z);
         Material m = b.getType();
         if (!m.isAir()) {
            if (treeMode >= 2) {
               TheringssmppluginMod.FrostSpec spec = this.frostSpecFor(b);
               if (spec != null) {
                  if (this.frostDisplays.size() < frostLimit) {
                     this.frostPlace(b, spec, own);
                  }
                  continue;
               }
            } else if (treeMode == 1) {
               if (Tag.LEAVES.isTagged(m)) {
                  this.snowPlace(b, Material.WHITE_WOOL, own);
                  continue;
               }

               if (Tag.LOGS.isTagged(m)) {
                  this.snowPlace(b, Material.PACKED_ICE, own);
                  continue;
               }
            }

            if (m == Material.SNOW
               || m == Material.SNOW_BLOCK
               || m == Material.ICE
               || m == Material.PACKED_ICE
               || m == Material.BLUE_ICE
               || m == Material.POWDER_SNOW
               || Tag.LEAVES.isTagged(m)
               || b.getState(false) instanceof TileState) {
               return;
            }

            if (b.isLiquid()) {
               if (m == Material.WATER && b.getRelative(BlockFace.UP).getType().isAir() && !this.iceAgeVisualOnly()) {
                  this.snowPlace(b, Material.ICE, own);
               }

               return;
            }

            if (!b.isPassable()) {
               Block above = b.getRelative(BlockFace.UP);
               Material am = above.getType();
               boolean clear = am.isAir() || above.isPassable() && above.isReplaceable() && !above.isLiquid();
               if (!clear) {
                  return;
               }

               if (this.naturalGround(m)) {
                  if (!am.isAir()) {
                     this.snowPlace(above, Material.AIR, own);
                  }

                  this.snowPlace(b, Material.SNOW_BLOCK, own);
               } else if (am.isAir()) {
                  this.snowPlace(above, Material.SNOW, own);
               }

               return;
            }
         }
      }
   }

   private void restoreIceAgeSnow(Map<Block, TheringssmppluginMod.SnowEdit> own) {
      for (Entry<Block, TheringssmppluginMod.SnowEdit> entry : own.entrySet()) {
         Block block = entry.getKey();
         this.revertSnowEdit(block, entry.getValue());
         this.iceAgeSnow.remove(block);
      }

      own.clear();
   }

   private boolean abilityIceAge(final Player player) {
      IceAgeFx.setScale(this.param(TheringssmppluginMod.Ability.ICE_AGE, "particleScale", 0.55));
      final World world = player.getWorld();
      final Location stormCenter = player.getLocation().clone();
      final double stormRadius = this.param(TheringssmppluginMod.Ability.ICE_AGE, "radius", 20.0);
      List<LivingEntity> targets = this.targetsAround(player, player.getLocation(), stormRadius, 6);
      final List<Location> spikes = new ArrayList<>();
      List<BlockDisplay> parts = new ArrayList<>();
      final Set<UUID> hitBefore = new HashSet<>();
      final Map<UUID, Long> lastTouch = new HashMap<>();
      final Map<Block, TheringssmppluginMod.SnowEdit> ownSnow = new HashMap<>();
      final double[] snowReach = new double[]{0.0};
      final boolean[] ended = new boolean[]{false};
      BukkitRunnable[] runner = new BukkitRunnable[]{null};
      Runnable[] self = new Runnable[]{null};
      final Runnable end = () -> {
         if (!ended[0]) {
            ended[0] = true;

            for (BlockDisplay d : new ArrayList<>(parts)) {
               this.removeIce(d);
            }

            this.restoreIceAgeSnow(ownSnow);
            world.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.5F, 0.6F);
            if (runner[0] != null) {
               runner[0].cancel();
            }

            this.activeStops.remove(self[0]);
         }
      };
      self[0] = end;
      this.activeStops.add(end);

      for (LivingEntity target : targets) {
         this.iceCluster(target.getLocation(), spikes, parts);
      }

      this.timed(30, (int)Math.round(this.param(TheringssmppluginMod.Ability.ICE_AGE, "spikeSeconds", 15.0) * 20.0), eruption -> {
         if (!ended[0] && player.isOnline() && spikes.size() <= this.paramInt(TheringssmppluginMod.Ability.ICE_AGE, "maxSpikes", 100)) {
            for (LivingEntity targetx : this.enemiesNear(player, stormCenter, stormRadius)) {
               if (targetx.getWorld().equals(world)) {
                  this.iceCluster(targetx.getLocation(), spikes, parts);
               }
            }

            for (int i = 0; i < 4; i++) {
               double a = RANDOM.nextDouble() * Math.PI * 2.0;
               double r = Math.sqrt(RANDOM.nextDouble()) * stormRadius;
               Location spot = stormCenter.clone().add(Math.cos(a) * r, 0.0, Math.sin(a) * r);
               spot.setY(world.getHighestBlockYAt(spot) + 1);
               if (Math.abs(spot.getY() - stormCenter.getY()) < 12.0) {
                  this.iceCluster(spot, spikes, parts);
               }
            }

            return true;
         } else {
            return false;
         }
      });
      world.playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT_FREEZE, 2.0F, 0.5F);
      world.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 2.0F, 0.5F);
      runner[0] = new BukkitRunnable() {
         int age = 0;

         public void run() {
            TheringssmppluginMod.Ability prev = TheringssmppluginMod.this.currentAbility;
            TheringssmppluginMod.this.currentAbility = TheringssmppluginMod.Ability.ICE_AGE;

            try {
               this.runBody();
            } finally {
               TheringssmppluginMod.this.currentAbility = prev;
            }
         }

         private void runBody() {
            if (!ended[0]
               && this.age
                  < (int)(
                     TheringssmppluginMod.this.param(TheringssmppluginMod.Ability.ICE_AGE, "seconds", 45.0)
                        * 20.0
                        * TheringssmppluginMod.this.durMult(TheringssmppluginMod.Ability.ICE_AGE)
                  )
               && player.isOnline()) {
               long now = System.currentTimeMillis();
               if (snowReach[0] < stormRadius) {
                  double from = snowReach[0];
                  double to = Math.min(stormRadius, from + 2.0);
                  int cx = stormCenter.getBlockX();
                  int cz = stormCenter.getBlockZ();
                  int reach = (int)Math.ceil(to);

                  for (int dx = -reach; dx <= reach; dx++) {
                     for (int dz = -reach; dz <= reach; dz++) {
                        double d = Math.hypot(dx, dz);
                        if (d > from && d <= to) {
                           TheringssmppluginMod.this.snowColumn(world, cx + dx, cz + dz, stormCenter.getBlockY() + 6, ownSnow);
                        }
                     }
                  }

                  snowReach[0] = to;
               }

               double windAngle = this.age * 0.012;
               double wx = Math.cos(windAngle) * 0.9;
               double wz = Math.sin(windAngle) * 0.9;

               for (Player var21 : world.getPlayers()) {
                  IceAgeFx.setViewer(var21);
                  Location vl = var21.getLocation();
                  if (!(vl.distanceSquared(stormCenter) > (stormRadius + 18.0) * (stormRadius + 18.0))) {
                     for (int k = 0; k < 70; k++) {
                        Location at = vl.clone()
                           .add(
                              (TheringssmppluginMod.RANDOM.nextDouble() - 0.5) * 30.0,
                              TheringssmppluginMod.RANDOM.nextDouble() * 12.0 - 3.0,
                              (TheringssmppluginMod.RANDOM.nextDouble() - 0.5) * 30.0
                           );
                        if (!(Math.hypot(at.getX() - stormCenter.getX(), at.getZ() - stormCenter.getZ()) > stormRadius)) {
                           TheringssmppluginMod.this.emitParticleV(
                              world,
                              Particle.SNOWFLAKE,
                              at,
                              0,
                              wx * (0.6 + TheringssmppluginMod.RANDOM.nextDouble() * 0.8),
                              -0.25 - TheringssmppluginMod.RANDOM.nextDouble() * 0.2,
                              wz * (0.6 + TheringssmppluginMod.RANDOM.nextDouble() * 0.8),
                              1.0
                           );
                        }
                     }

                     for (int kx = 0; kx < 12; kx++) {
                        Location at = vl.clone()
                           .add(
                              (TheringssmppluginMod.RANDOM.nextDouble() - 0.5) * 26.0,
                              TheringssmppluginMod.RANDOM.nextDouble() * 6.0 - 1.0,
                              (TheringssmppluginMod.RANDOM.nextDouble() - 0.5) * 26.0
                           );
                        if (!(Math.hypot(at.getX() - stormCenter.getX(), at.getZ() - stormCenter.getZ()) > stormRadius)) {
                           TheringssmppluginMod.this.emitParticleV(world, Particle.WHITE_ASH, at, 0, wx * 1.2, -0.05, wz * 1.2, 1.0);
                        }
                     }

                     for (int kxx = 0; kxx < 6; kxx++) {
                        Location at = vl.clone()
                           .add(
                              (TheringssmppluginMod.RANDOM.nextDouble() - 0.5) * 24.0,
                              -0.5 + TheringssmppluginMod.RANDOM.nextDouble() * 2.5,
                              (TheringssmppluginMod.RANDOM.nextDouble() - 0.5) * 24.0
                           );
                        if (!(Math.hypot(at.getX() - stormCenter.getX(), at.getZ() - stormCenter.getZ()) > stormRadius)) {
                           TheringssmppluginMod.this.emitParticleV(world, Particle.CLOUD, at, 0, wx * 0.4, 0.0, wz * 0.4, 0.6);
                        }
                     }

                     if (this.age % 40 == 0) {
                        var21.playSound(vl, Sound.ITEM_ELYTRA_FLYING, 0.3F, 0.5F);
                     }
                  }
               }

               IceAgeFx.setViewer(null);
               if (this.age % 20 == 0) {
                  world.playSound(stormCenter, Sound.ENTITY_BREEZE_WIND_BURST, 1.0F, 0.5F);

                  for (LivingEntity e : TheringssmppluginMod.this.enemiesNear(player, stormCenter, stormRadius)) {
                     e.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 1, true, true, true));
                     e.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 50, 0, true, true, true));
                     TheringssmppluginMod.this.cryoFreezingEffect(e, 50);
                  }
               }

               IceAgeFx.prepare(world, spikes);

               for (Location s : spikes) {
                  for (LivingEntity e : IceAgeFx.near(world, s, 1.2, 3.0, 1.2)) {
                     if (TheringssmppluginMod.this.isEnemy(player, e)) {
                        Location l = e.getLocation();
                        if (!(Math.hypot(l.getX() - s.getX(), l.getZ() - s.getZ()) > 0.5 + e.getWidth() / 2.0)
                           && !(l.getY() < s.getY() - 0.5)
                           && !(l.getY() > s.getY() + 2.8)) {
                           UUID id = e.getUniqueId();
                           if (now - lastTouch.getOrDefault(id, 0L) >= 1000L) {
                              lastTouch.put(id, now);
                              e.setNoDamageTicks(0);
                              if (hitBefore.add(id)) {
                                 TheringssmppluginMod var10000 = TheringssmppluginMod.this;
                                 Player var10001 = player;
                                 RingDamage.hint("ICE_AGE");
                                 var10000.abilityDamage(var10001, e, 10.0);
                                 e.setVelocity(new Vector(0.0, 0.7, 0.0));
                              } else {
                                 TheringssmppluginMod var33 = TheringssmppluginMod.this;
                                 Player var34 = player;
                                 RingDamage.hint("ICE_AGE");
                                 var33.abilityDamage(var34, e, 6.0);
                                 e.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 1, true, true, true));
                                 e.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 80, 1, true, true, true));
                              }

                              TheringssmppluginMod.this.emitParticle(world, Particle.SNOWFLAKE, e.getLocation().add(0.0, 1.0, 0.0), 25, 0.3, 0.5, 0.3, 0.05);
                              world.playSound(e.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0F, 1.2F);
                           }
                        }
                     }
                  }
               }

               IceAgeFx.release();
               this.age += 4;
            } else {
               end.run();
            }
         }
      };
      runner[0].runTaskTimer(this, 2L, 4L);
      this.msg(player, "Ice Age! The area is a snow storm", NamedTextColor.BLUE);
      return true;
   }

   private boolean keepRingsOnDeath() {
      return this.getConfig().getBoolean("death.keep-rings", true);
   }

   private boolean soulbound() {
      return this.getConfig().getBoolean("rings.soulbound", true);
   }

   private boolean ringLevelLoss() {
      return this.getConfig().getBoolean("death.level-loss", true);
   }

   private int deathsPerLevel() {
      return Math.max(1, this.getConfig().getInt("death.deaths-per-level", 1));
   }

   boolean canLower(ItemStack item) {
      TheringssmppluginMod.Ring ring = this.ringOf(item);
      return ring != null && this.shifted(ring, item, -1) != null;
   }

   private ItemStack lowered(Player player, ItemStack item, List<Component> notices) {
      TheringssmppluginMod.Ring ring = this.ringOf(item);
      ItemStack down = ring == null ? null : this.shifted(ring, item, -1);
      if (down == null) {
         return item;
      } else {
         TheringssmppluginMod.Ring now = this.ringOf(down);
         if (now != ring && ring.id.equals(player.getPersistentDataContainer().get(this.selectedKey, PersistentDataType.STRING))) {
            player.getPersistentDataContainer().set(this.selectedKey, PersistentDataType.STRING, now.id);
         }

         notices.add(Component.text("You died: your " + now.displayName + " dropped to Level " + (this.levelOf(now, down) + 1) + "/5", NamedTextColor.RED));
         return down;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onRingDeath(PlayerDeathEvent event) {
      RingDamage.death(event);
      Player player = event.getEntity();
      UUID id = player.getUniqueId();
      boolean keepInventory = event.getKeepInventory();
      PlayerInventory inv = player.getInventory();
      List<ItemStack> drops = event.getDrops();
      List<Component> notices = new ArrayList<>();
      if (this.energyDropOnDeath && this.energyDropAmount > 0 && EnergyRule.hasEnergy(this, keepInventory, inv, drops)) {
         int remaining = this.energyDropAmount;

         while (remaining > 0) {
            int n = Math.min(remaining, this.energyMaxStack);
            ItemStack energy = this.createEnergy(n);
            if (keepInventory) {
               player.getWorld().dropItemNaturally(player.getLocation(), energy);
            } else {
               drops.add(energy);
            }

            remaining -= n;
         }

         notices.add(Component.text("You dropped " + this.energyDropAmount + " energy.", NamedTextColor.AQUA));
      }

      if (this.ringLevelLoss()) {
         boolean lowerable = false;
         if (keepInventory) {
            for (ItemStack item : inv.getContents()) {
               lowerable |= this.canLower(item);
            }
         } else {
            for (ItemStack item : drops) {
               lowerable |= this.canLower(item);
            }
         }

         if (lowerable) {
            int deaths = (Integer)player.getPersistentDataContainer().getOrDefault(this.deathCountKey, PersistentDataType.INTEGER, 0) + 1;
            int needed = this.deathsPerLevel();
            if (deaths >= needed) {
               deaths = 0;
               notices.add(Component.text("You lost a ring level.", NamedTextColor.GRAY));
               if (keepInventory) {
                  int size = inv.getContents().length;

                  for (int slot = 0; slot < size; slot++) {
                     ItemStack item = inv.getItem(slot);
                     if (this.canLower(item)) {
                        inv.setItem(slot, this.lowered(player, item, notices));
                     }
                  }
               } else {
                  for (int i = 0; i < drops.size(); i++) {
                     if (this.canLower(drops.get(i))) {
                        drops.set(i, this.lowered(player, drops.get(i), notices));
                     }
                  }
               }
            } else {
               notices.add(Component.text("Death " + deaths + "/" + needed + ": your rings lose a level at " + needed + " deaths.", NamedTextColor.GRAY));
            }

            player.getPersistentDataContainer().set(this.deathCountKey, PersistentDataType.INTEGER, deaths);
         }
      }

      if (!keepInventory && (this.soulbound() || this.keepRingsOnDeath())) {
         List<ItemStack> kept = new ArrayList<>();
         Iterator<ItemStack> it = drops.iterator();

         while (it.hasNext()) {
            ItemStack drop = it.next();
            if (this.ringOf(drop) != null) {
               kept.add(drop);
               it.remove();
            }
         }

         if (!kept.isEmpty()) {
            ItemStack[] array = kept.toArray(new ItemStack[0]);
            this.keptRings.put(id, array);
            player.getPersistentDataContainer().set(this.keptRingsKey, PersistentDataType.BYTE_ARRAY, ItemStack.serializeItemsAsBytes(array));
         }
      }

      if (!notices.isEmpty()) {
         this.deathNotices.put(id, notices);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingSoulboundDrop(PlayerDropItemEvent event) {
      if (this.soulbound() && this.ringOf(event.getItemDrop().getItemStack()) != null) {
         event.setCancelled(true);
         this.msg(event.getPlayer(), "Your ring is soulbound and can't be dropped.", NamedTextColor.RED);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingSoulboundClick(InventoryClickEvent event) {
      if (this.soulbound() && event.getSlotType() == SlotType.OUTSIDE && this.ringOf(event.getCursor()) != null) {
         event.setCancelled(true);
      }
   }

   private static boolean isBundleItem(ItemStack item) {
      return item != null && item.getType().name().endsWith("BUNDLE");
   }

   private void ringLockedMsg(Player player) {
      this.msg(player, "Your ring is locked to your inventory.", NamedTextColor.RED);
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingLockClick(InventoryClickEvent event) {
      if (this.soulbound() && event.getWhoClicked() instanceof Player player) {
         Inventory top = event.getView().getTopInventory();
         if (top.getType() != InventoryType.CREATIVE && event.getClickedInventory() != null) {
            ItemStack cursor = event.getCursor();
            ItemStack current = event.getCurrentItem();
            ClickType click = event.getClick();
            boolean inTop = event.getRawSlot() < top.getSize();
            boolean block = false;
            if ((this.ringOf(cursor) == null || !isBundleItem(current)) && (!isBundleItem(cursor) || this.ringOf(current) == null)) {
               if (inTop) {
                  switch (event.getAction()) {
                     case PLACE_ALL:
                     case PLACE_ONE:
                     case PLACE_SOME:
                     case SWAP_WITH_CURSOR:
                        block = this.ringOf(cursor) != null;
                  }

                  if (click == ClickType.NUMBER_KEY) {
                     int button = event.getHotbarButton();
                     block |= button >= 0 && this.ringOf(player.getInventory().getItem(button)) != null;
                  } else if (click == ClickType.SWAP_OFFHAND) {
                     block |= this.ringOf(player.getInventory().getItemInOffHand()) != null;
                  }
               } else if (click.isShiftClick() && this.ringOf(current) != null && top.getType() != InventoryType.CRAFTING) {
                  block = true;
               }
            } else {
               block = true;
            }

            if (block) {
               event.setCancelled(true);
               this.ringLockedMsg(player);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingLockDrag(InventoryDragEvent event) {
      if (this.soulbound() && event.getWhoClicked() instanceof Player player && this.ringOf(event.getOldCursor()) != null) {
         Inventory top = event.getView().getTopInventory();
         if (top.getType() != InventoryType.CREATIVE) {
            for (int raw : event.getRawSlots()) {
               if (raw < top.getSize()) {
                  event.setCancelled(true);
                  this.ringLockedMsg(player);
                  return;
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingLockMove(InventoryMoveItemEvent event) {
      if (this.soulbound() && this.ringOf(event.getItem()) != null) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingLockHopperPickup(InventoryPickupItemEvent event) {
      if (this.soulbound() && this.ringOf(event.getItem().getItemStack()) != null) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingLockMobPickup(EntityPickupItemEvent event) {
      if (this.soulbound() && !(event.getEntity() instanceof Player) && this.ringOf(event.getItem().getItemStack()) != null) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingLockEntity(PlayerInteractEntityEvent event) {
      if (this.soulbound()) {
         Entity target = event.getRightClicked();
         if (target instanceof ItemFrame || target instanceof Allay) {
            if (this.ringOf(event.getPlayer().getInventory().getItem(event.getHand())) != null) {
               event.setCancelled(true);
               this.ringLockedMsg(event.getPlayer());
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingLockArmorStand(PlayerArmorStandManipulateEvent event) {
      if (this.soulbound() && this.ringOf(event.getPlayerItem()) != null) {
         event.setCancelled(true);
         this.ringLockedMsg(event.getPlayer());
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onRingLockPot(PlayerInteractEvent event) {
      if (this.soulbound()
         && event.getAction() == Action.RIGHT_CLICK_BLOCK
         && event.getClickedBlock() != null
         && event.getClickedBlock().getType() == Material.DECORATED_POT
         && this.ringOf(event.getItem()) != null) {
         event.setUseInteractedBlock(Result.DENY);
         this.ringLockedMsg(event.getPlayer());
      }
   }

   @EventHandler
   public void onRingRespawn(PlayerRespawnEvent event) {
      UUID id = event.getPlayer().getUniqueId();
      this.later(() -> {
         Player player = Bukkit.getPlayer(id);
         if (player != null && !player.isDead()) {
            this.restoreKeptRings(player);
            List<Component> notices = this.deathNotices.remove(id);
            if (notices != null) {
               for (Component notice : notices) {
                  player.sendMessage(notice);
               }
            }
         }
      }, 1L);
   }

   private void restoreKeptRings(Player player) {
      UUID id = player.getUniqueId();
      ItemStack[] rings = this.keptRings.remove(id);
      byte[] saved = (byte[])player.getPersistentDataContainer().get(this.keptRingsKey, PersistentDataType.BYTE_ARRAY);
      player.getPersistentDataContainer().remove(this.keptRingsKey);
      if (rings == null && saved != null) {
         rings = ItemStack.deserializeItemsFromBytes(saved);
      }

      if (rings != null) {
         for (ItemStack ring : rings) {
            if (ring != null && !ring.getType().isAir()) {
               if (this.offhandOnly && this.ringOf(ring) != null && player.getInventory().getItemInOffHand().getType().isAir()) {
                  player.getInventory().setItemInOffHand(ring);
               } else {
                  for (ItemStack leftover : player.getInventory().addItem(new ItemStack[]{ring}).values()) {
                     player.getWorld().dropItemNaturally(player.getLocation(), leftover);
                  }
               }
            }
         }

         this.refreshRings(player);
      }
   }

   private boolean isStaff(CommandSender sender) {
      return this.canGive(sender) || this.canMod(sender);
   }

   private static Boolean parseToggle(String word) {
      String var1 = word.toLowerCase();
      switch (var1) {
         case "on":
         case "true":
         case "yes":
         case "enable":
         case "enabled":
            return Boolean.TRUE;
         case "off":
         case "false":
         case "no":
         case "disable":
         case "disabled":
            return Boolean.FALSE;
         default:
            return null;
      }
   }

   private boolean cmdKeepRings(CommandSender sender, String[] args) {
      if (!this.isStaff(sender)) {
         sender.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
         return true;
      } else {
         boolean on = !this.keepRingsOnDeath();
         if (args.length >= 1) {
            Boolean value = parseToggle(args[0]);
            if (value == null) {
               sender.sendMessage(Component.text("Usage: /keeprings [on|off]", NamedTextColor.YELLOW));
               return true;
            }

            on = value;
         }

         this.getConfig().set("death.keep-rings", on);
         this.saveConfig();
         sender.sendMessage(
            on
               ? Component.text("Keep rings on death: ON. Rings stay with their owner when they die.", NamedTextColor.GREEN)
               : Component.text("Keep rings on death: OFF. Rings drop with everything else when their owner dies.", NamedTextColor.YELLOW)
         );
         return true;
      }
   }

   private boolean cmdRingLevelLoss(CommandSender sender, String[] args) {
      if (!this.isStaff(sender)) {
         sender.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
         return true;
      } else if (args.length >= 1 && args[0].equalsIgnoreCase("status")) {
         this.sendLevelLossStatus(sender);
         return true;
      } else if (args.length < 1 || !args[0].equalsIgnoreCase("deaths")) {
         boolean on = !this.ringLevelLoss();
         if (args.length >= 1) {
            Boolean value = parseToggle(args[0]);
            if (value == null) {
               sender.sendMessage(Component.text("Usage: /ringlevelloss [on|off|status|deaths <number>]", NamedTextColor.YELLOW));
               return true;
            }

            on = value;
         }

         this.getConfig().set("death.level-loss", on);
         this.saveConfig();
         this.sendLevelLossStatus(sender);
         return true;
      } else if (args.length < 2) {
         sender.sendMessage(
            Component.text(
               "Rings lose a level every " + this.deathsPerLevel() + " death(s). Change it with /ringlevelloss deaths <1-100>", NamedTextColor.YELLOW
            )
         );
         return true;
      } else {
         int deaths;
         try {
            deaths = Integer.parseInt(args[1]);
         } catch (NumberFormatException var5) {
            deaths = 0;
         }

         if (deaths >= 1 && deaths <= 100) {
            this.getConfig().set("death.deaths-per-level", deaths);
            this.saveConfig();
            this.sendLevelLossStatus(sender);
            return true;
         } else {
            sender.sendMessage(Component.text("Usage: /ringlevelloss deaths <1-100>", NamedTextColor.YELLOW));
            return true;
         }
      }
   }

   private void sendLevelLossStatus(CommandSender sender) {
      if (this.ringLevelLoss()) {
         sender.sendMessage(
            Component.text(
               "Ring level loss: ON. Every " + this.deathsPerLevel() + " death(s) each ring drops one level (Level 1 is the lowest).", NamedTextColor.GREEN
            )
         );
      } else {
         sender.sendMessage(
            Component.text(
               "Ring level loss: OFF. Dying never lowers a ring (it would take " + this.deathsPerLevel() + " death(s) per level if turned on).",
               NamedTextColor.YELLOW
            )
         );
      }
   }

   private boolean cmdRingCommands(CommandSender sender, String[] args) {
      if (!this.isStaff(sender)) {
         sender.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
         return true;
      } else {
         sender.sendMessage(
            Component.text("Rings SMP commands (" + this.pluginCommands.size() + ")", NamedTextColor.GOLD, new TextDecoration[]{TextDecoration.BOLD})
         );
         sender.sendMessage(Component.text("Only ops see this list. Everyone else only sees the commands their rings unlock.", NamedTextColor.DARK_GRAY));

         for (TheringssmppluginMod.FnCommand command : this.pluginCommands) {
            Component line = ((TextComponent)Component.text(command.getUsage(), NamedTextColor.YELLOW)
                  .clickEvent(ClickEvent.suggestCommand("/" + command.getName() + " ")))
               .append(Component.text("  [" + command.needs + "]", NamedTextColor.AQUA));
            if (!command.getAliases().isEmpty()) {
               List<String> aliases = new ArrayList<>();

               for (String alias : command.getAliases()) {
                  aliases.add("/" + alias);
               }

               line = line.append(Component.text("  (" + String.join(", ", aliases) + ")", NamedTextColor.DARK_GRAY));
            }

            sender.sendMessage(line);
            sender.sendMessage(Component.text("   " + command.getDescription(), NamedTextColor.GRAY));
         }

         return true;
      }
   }

   private boolean canGive(CommandSender sender) {
      return this.isAdmin(sender) || sender.hasPermission("theringssmpplugin.give");
   }

   private static List<TheringssmppluginMod.Ring> normalRings() {
      List<TheringssmppluginMod.Ring> out = new ArrayList<>();

      for (TheringssmppluginMod.Ring ring : TheringssmppluginMod.Ring.values()) {
         if (!EXTRA_RINGS.contains(ring)) {
            out.add(ring);
         }
      }

      return out;
   }

   private List<String> giveableIds() {
      List<String> ids = new ArrayList<>();

      for (TheringssmppluginMod.Ring ring : normalRings()) {
         ids.add(ring.id);
      }

      return ids;
   }

   private List<String> extraIds() {
      List<String> ids = new ArrayList<>();

      for (TheringssmppluginMod.Ring ring : EXTRA_RINGS) {
         ids.add(ring.id);
      }

      return ids;
   }

   private List<String> ringIds() {
      List<String> ids = new ArrayList<>();

      for (TheringssmppluginMod.Ring ring : TheringssmppluginMod.Ring.values()) {
         ids.add(ring.id);
      }

      return ids;
   }

   private List<String> filter(List<String> options, String typed) {
      List<String> out = new ArrayList<>();

      for (String option : options) {
         if (option.toLowerCase().startsWith(typed.toLowerCase())) {
            out.add(option);
         }
      }

      return out;
   }

   private List<String> completeAbility(CommandSender sender, String[] args) {
      if (args.length == 1) {
         return this.filter(List.of("1", "2", "3", "4", "ring", "mode", "list"), args[0]);
      } else if (args.length != 2 || !args[0].matches("[1-4]") && !args[0].equalsIgnoreCase("ring")) {
         return args.length == 2 && args[0].equalsIgnoreCase("mode") ? this.filter(List.of("commands", "click"), args[1]) : List.of();
      } else {
         return this.filter(this.ringIds(), args[1]);
      }
   }

   private List<String> completePlayers(CommandSender sender, String[] args) {
      List<String> out = new ArrayList<>();
      if (args.length == 1) {
         for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
               out.add(p.getName());
            }
         }
      }

      return out;
   }

   private List<String> completeGive(CommandSender sender, String[] args) {
      if (!this.canGive(sender)) {
         return List.of();
      } else if (args.length == 1) {
         List<String> options = new ArrayList<>(this.giveableIds());
         options.add("all");
         return this.filter(options, args[0]);
      } else if (args.length == 2) {
         return this.completePlayers(sender, new String[]{args[1]});
      } else {
         return args.length == 3 ? List.of("1", "5") : List.of();
      }
   }

   private boolean cmdGive(CommandSender sender, String[] args) {
      if (!this.canGive(sender)) {
         sender.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
         return true;
      } else if (args.length == 0) {
         sender.sendMessage(Component.text("Usage: /ring <type|all> [player] [amount]", NamedTextColor.YELLOW));
         sender.sendMessage(Component.text("Types: " + String.join(", ", this.giveableIds()), NamedTextColor.GRAY));
         sender.sendMessage(Component.text("Extra rings are in /extrarings", NamedTextColor.DARK_GRAY));
         return true;
      } else {
         boolean all = args[0].equalsIgnoreCase("all");
         TheringssmppluginMod.Ring ring = all ? null : TheringssmppluginMod.Ring.fromId(args[0]);
         if (ring != null && EXTRA_RINGS.contains(ring)) {
            sender.sendMessage(Component.text(ring.displayName + " is an extra ring. Use /extrarings " + ring.id, NamedTextColor.YELLOW));
            return true;
         } else if (!all && ring == null) {
            sender.sendMessage(Component.text("Unknown ring. Types: " + String.join(", ", this.giveableIds()) + ", all", NamedTextColor.RED));
            return true;
         } else {
            Player target;
            if (args.length >= 2) {
               target = Bukkit.getPlayerExact(args[1]);
               if (target == null) {
                  sender.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
                  return true;
               }
            } else {
               if (!(sender instanceof Player self)) {
                  sender.sendMessage(Component.text("Specify a player.", NamedTextColor.RED));
                  return true;
               }

               target = self;
            }

            int amount = 1;
            if (args.length >= 3) {
               try {
                  amount = Math.max(1, Math.min(16, Integer.parseInt(args[2])));
               } catch (NumberFormatException var10) {
                  sender.sendMessage(Component.text("Invalid amount.", NamedTextColor.RED));
                  return true;
               }
            }

            if (all) {
               for (TheringssmppluginMod.Ring r : normalRings()) {
                  this.giveRing(target, r, 1);
               }

               sender.sendMessage(Component.text("Gave all " + normalRings().size() + " rings to " + target.getName() + ".", NamedTextColor.LIGHT_PURPLE));
            } else {
               this.giveRing(target, ring, amount);
               sender.sendMessage(Component.text("Gave " + amount + " " + ring.displayName + "(s) to " + target.getName() + ".", ring.color));
            }

            return true;
         }
      }
   }

   private boolean cmdExtraRings(CommandSender sender, String[] args) {
      if (!this.canGive(sender)) {
         sender.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
         return true;
      } else if (args.length != 0) {
         TheringssmppluginMod.Ring ring = TheringssmppluginMod.Ring.fromId(args[0]);
         if (ring != null && EXTRA_RINGS.contains(ring)) {
            Player target;
            if (args.length >= 2) {
               target = Bukkit.getPlayerExact(args[1]);
               if (target == null) {
                  sender.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
                  return true;
               }
            } else {
               if (!(sender instanceof Player self)) {
                  sender.sendMessage(Component.text("Specify a player.", NamedTextColor.RED));
                  return true;
               }

               target = self;
            }

            int amount = 1;
            if (args.length >= 3) {
               try {
                  amount = Math.max(1, Math.min(16, Integer.parseInt(args[2])));
               } catch (NumberFormatException var8) {
                  sender.sendMessage(Component.text("Invalid amount.", NamedTextColor.RED));
                  return true;
               }
            }

            this.giveRing(target, ring, amount);
            sender.sendMessage(Component.text("Gave " + amount + " " + ring.displayName + "(s) to " + target.getName() + ".", ring.color));
            return true;
         } else {
            sender.sendMessage(Component.text("Not an extra ring. Extras: " + String.join(", ", this.extraIds()), NamedTextColor.RED));
            return true;
         }
      } else {
         sender.sendMessage(Component.text("Extra rings (these never appear in slots or /ring):", NamedTextColor.GOLD));

         for (TheringssmppluginMod.Ring ring : EXTRA_RINGS) {
            sender.sendMessage(
               ((TextComponent)Component.text(" - " + ring.displayName, ring.color).append(Component.text("  /extrarings " + ring.id, NamedTextColor.GRAY)))
                  .clickEvent(ClickEvent.suggestCommand("/extrarings " + ring.id))
            );
         }

         return true;
      }
   }

   private List<String> completeExtraRings(CommandSender sender, String[] args) {
      if (!this.canGive(sender)) {
         return List.of();
      } else if (args.length == 1) {
         return this.filter(this.extraIds(), args[0]);
      } else if (args.length == 2) {
         return this.completePlayers(sender, new String[]{args[1]});
      } else {
         return args.length == 3 ? List.of("1", "5") : List.of();
      }
   }

   private ItemStack createEnergy(int amount) {
      ItemStack item = new ItemStack(Material.ECHO_SHARD, Math.max(1, Math.min(this.energyMaxStack, amount)));
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text("Energy", NamedTextColor.AQUA, new TextDecoration[]{TextDecoration.BOLD}).decoration(TextDecoration.ITALIC, false));
      meta.lore(
         List.of(
            this.plain("Right-click to add 1 energy to a ring", NamedTextColor.GRAY),
            this.plain("Each energy raises the ring one level (max Level 5)", NamedTextColor.GRAY),
            this.plain("Hold a ring in your other hand, or pick one with /ability ring", NamedTextColor.DARK_GRAY)
         )
      );
      meta.setEnchantmentGlintOverride(false);
      meta.setMaxStackSize(this.energyMaxStack);
      meta.setItemModel(new NamespacedKey("theringssmp", "energy_vial"));
      meta.getPersistentDataContainer().set(this.energyKey, PersistentDataType.BYTE, (byte)1);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createReroller() {
      ItemStack item = new ItemStack(Material.NETHER_STAR);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(
         Component.text("Ring Reroller", NamedTextColor.LIGHT_PURPLE, new TextDecoration[]{TextDecoration.BOLD}).decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(
         List.of(
            this.plain("Hold a ring in your offhand and right-click", NamedTextColor.GRAY),
            this.plain("to turn it into a different random ring", NamedTextColor.GRAY),
            this.plain("The ring keeps its level. One use.", NamedTextColor.DARK_GRAY)
         )
      );
      meta.setEnchantmentGlintOverride(false);
      meta.setItemModel(new NamespacedKey("theringssmp", "ring_reroller"));
      meta.getPersistentDataContainer().set(this.rerollerKey, PersistentDataType.BYTE, (byte)1);
      item.setItemMeta(meta);
      return item;
   }

   private boolean isReroller(ItemStack item) {
      return item != null
         && item.getType() == Material.NETHER_STAR
         && item.hasItemMeta()
         && item.getItemMeta().getPersistentDataContainer().has(this.rerollerKey, PersistentDataType.BYTE);
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onRerollerUse(PlayerInteractEvent event) {
      if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
         if (event.getHand() == EquipmentSlot.HAND) {
            Player player = event.getPlayer();
            PlayerInventory inv = player.getInventory();
            if (this.isReroller(inv.getItemInMainHand())) {
               event.setCancelled(true);
               if (!this.isAbstracted(player)) {
                  int slot = -1;
                  if (this.ringOf(inv.getItemInOffHand()) != null) {
                     slot = 40;
                  } else if (!this.offhandOnly) {
                     ItemStack[] contents = inv.getContents();

                     for (int i = 0; i < contents.length && slot < 0; i++) {
                        if (this.ringOf(contents[i]) != null) {
                           slot = i;
                        }
                     }
                  }

                  if (slot < 0) {
                     this.msg(player, "Hold the ring you want to reroll in your offhand.", NamedTextColor.YELLOW);
                  } else {
                     TheringssmppluginMod.Ring current = this.ringOf(inv.getItem(slot));
                     if (!normalRings().contains(current)) {
                        this.msg(player, "This ring can't be rerolled.", NamedTextColor.RED);
                     } else {
                        TheringssmppluginMod.Ring next = this.rerollSlot(player, slot);
                        if (next == null) {
                           this.msg(player, "There is no other ring to turn it into.", NamedTextColor.RED);
                        } else {
                           ItemStack held = inv.getItemInMainHand();
                           held.setAmount(held.getAmount() - 1);
                           inv.setItemInMainHand(held.getAmount() <= 0 ? null : held);
                           this.msg(player, "Rerolled: " + current.displayName + " is now the " + next.displayName + "!", next.color);
                           this.refreshRings(player);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private TheringssmppluginMod.Ring rerollSlot(Player player, int slot) {
      PlayerInventory inv = player.getInventory();
      ItemStack old = inv.getItem(slot);
      TheringssmppluginMod.Ring current = this.ringOf(old);
      if (current != null && normalRings().contains(current)) {
         List<TheringssmppluginMod.Ring> pool = new ArrayList<>(normalRings());
         pool.remove(current);
         pool.removeAll(this.disabledRings);
         if (pool.isEmpty()) {
            return null;
         } else {
            TheringssmppluginMod.Ring next = pool.get(RANDOM.nextInt(pool.size()));
            inv.setItem(slot, this.createRing(next, this.levelOf(current, old)));
            Location at = player.getLocation().add(0.0, 1.0, 0.0);
            player.getWorld().playSound(at, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.2F, 0.8F);
            player.getWorld().playSound(at, Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
            this.emitParticle(player.getWorld(), Particle.END_ROD, at, 40, 0.5, 0.8, 0.5, 0.1);
            return next;
         }
      } else {
         return null;
      }
   }

   private int rerollPlayer(Player target) {
      int rerolled = 0;

      for (int slot : this.ringSlots(target)) {
         if (!this.offhandOnly || slot == 40) {
            TheringssmppluginMod.Ring before = this.ringOf(target.getInventory().getItem(slot));
            TheringssmppluginMod.Ring after = this.rerollSlot(target, slot);
            if (after != null) {
               rerolled++;
               this.msg(target, "Your " + before.displayName + " was rerolled into the " + after.displayName + "!", after.color);
            }
         }
      }

      this.refreshRings(target);
      return rerolled;
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEnergyBurn(EntityDamageEvent event) {
      if (event.getEntity() instanceof Item drop && this.isEnergy(drop.getItemStack())) {
         switch (event.getCause()) {
            case FIRE:
            case FIRE_TICK:
            case LAVA:
            case HOT_FLOOR:
               event.setCancelled(true);
               drop.setFireTicks(0);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEnergyCombust(EntityCombustEvent event) {
      if (event.getEntity() instanceof Item drop && this.isEnergy(drop.getItemStack())) {
         event.setCancelled(true);
      }
   }

   private boolean isEnergy(ItemStack item) {
      return item != null
         && item.getType() == Material.ECHO_SHARD
         && item.hasItemMeta()
         && this.energyKey != null
         && item.getItemMeta().getPersistentDataContainer().has(this.energyKey, PersistentDataType.BYTE);
   }

   private int ringSlot(Player player, TheringssmppluginMod.Ring ring) {
      PlayerInventory inv = player.getInventory();
      if (this.ringOf(inv.getItemInMainHand()) == ring) {
         return inv.getHeldItemSlot();
      } else if (this.ringOf(inv.getItemInOffHand()) == ring) {
         return 40;
      } else {
         ItemStack[] contents = inv.getContents();

         for (int i = 0; i < contents.length; i++) {
            if (this.ringOf(contents[i]) == ring) {
               return i;
            }
         }

         return -1;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEnergyUse(PlayerInteractEvent event) {
      if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
         EquipmentSlot hand = event.getHand();
         if (hand != null) {
            Player player = event.getPlayer();
            PlayerInventory inv = player.getInventory();
            ItemStack held = inv.getItem(hand);
            if (this.isEnergy(held)) {
               if (event.getAction() != Action.RIGHT_CLICK_BLOCK
                  || event.getClickedBlock() == null
                  || !event.getClickedBlock().getType().isInteractable()
                  || player.isSneaking()) {
                  event.setCancelled(true);
                  if (hand != EquipmentSlot.OFF_HAND || !this.isEnergy(inv.getItemInMainHand())) {
                     if (!this.isAbstracted(player)) {
                        EnumSet<TheringssmppluginMod.Ring> owned = this.refreshRings(player);
                        if (owned.isEmpty()) {
                           this.msg(player, "You don't have a ring.", NamedTextColor.RED);
                        } else {
                           TheringssmppluginMod.Ring ring = this.resolveRing(player, owned);
                           if (ring == null) {
                              this.msg(player, "Hold a ring in your other hand, or pick one with /ability ring <ring>.", NamedTextColor.YELLOW);
                           } else {
                              int slot = this.ringSlot(player, ring);
                              if (slot >= 0) {
                                 ItemStack current = inv.getItem(slot);
                                 if (this.levelOf(ring, current) >= 4) {
                                    this.msg(player, ring.displayName + " is already at the max level.", NamedTextColor.YELLOW);
                                 } else {
                                    ItemStack moved = this.shifted(ring, current, 1);
                                    if (moved == null) {
                                       this.msg(player, ring.displayName + " can't take energy.", NamedTextColor.RED);
                                    } else {
                                       int left = held.getAmount() - 1;
                                       ItemStack rest = held.clone();
                                       rest.setAmount(Math.max(1, left));
                                       inv.setItem(hand, left <= 0 ? null : rest);
                                       inv.setItem(slot, moved);
                                       TheringssmppluginMod.Ring now = this.ringOf(moved);
                                       if (now != ring && ring.id.equals(player.getPersistentDataContainer().get(this.selectedKey, PersistentDataType.STRING))) {
                                          player.getPersistentDataContainer().set(this.selectedKey, PersistentDataType.STRING, now.id);
                                       }

                                       this.refreshRings(player);
                                       int level = this.levelOf(now, moved) + 1;
                                       this.msg(
                                          player,
                                          "+1 energy: "
                                             + now.displayName
                                             + " is now Level "
                                             + level
                                             + "/5"
                                             + (this.levelReduction(level - 1) > 0.0 ? " (cooldowns -" + num(this.levelReduction(level - 1)) + "%)" : ""),
                                          now.color
                                       );
                                       player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 0.8F + 0.1F * level);
                                       this.emitParticle(
                                          player.getWorld(),
                                          Particle.DUST,
                                          player.getLocation().add(0.0, 1.2, 0.0),
                                          25,
                                          0.4,
                                          0.5,
                                          0.4,
                                          0.0,
                                          new DustOptions(now.dust, 1.3F)
                                       );
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean cmdEnergy(CommandSender sender, String[] args) {
      if (!this.canGive(sender)) {
         sender.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
         return true;
      } else {
         Player target = sender instanceof Player self ? self : null;
         int amount = 1;
         String playerArg = args.length >= 1 ? args[0] : null;
         String amountArg = args.length >= 2 ? args[1] : null;
         if (args.length == 1 && args[0].matches("\\d+")) {
            playerArg = null;
            amountArg = args[0];
         }

         if (playerArg != null) {
            target = Bukkit.getPlayerExact(playerArg);
            if (target == null) {
               sender.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
               return true;
            }
         }

         if (target == null) {
            sender.sendMessage(Component.text("Specify a player.", NamedTextColor.RED));
            return true;
         } else {
            if (amountArg != null) {
               try {
                  amount = Math.max(1, Math.min(64, Integer.parseInt(amountArg)));
               } catch (NumberFormatException var12) {
                  sender.sendMessage(Component.text("Invalid amount.", NamedTextColor.RED));
                  return true;
               }
            }

            int remaining = amount;

            while (remaining > 0) {
               int stack = Math.min(this.energyMaxStack, remaining);
               Map<Integer, ItemStack> leftover = target.getInventory().addItem(new ItemStack[]{this.createEnergy(stack)});

               for (ItemStack extra : leftover.values()) {
                  target.getWorld().dropItemNaturally(target.getLocation(), extra);
               }

               remaining -= stack;
            }

            sender.sendMessage(Component.text("Gave " + amount + " Energy to " + target.getName() + ".", NamedTextColor.AQUA));
            return true;
         }
      }
   }

   private static TheringssmppluginMod.Ring[] lineOf(TheringssmppluginMod.Ring ring) {
      for (TheringssmppluginMod.Ring[] line : RING_LINES) {
         for (TheringssmppluginMod.Ring r : line) {
            if (r == ring) {
               return line;
            }
         }
      }

      return null;
   }

   private int levelOf(TheringssmppluginMod.Ring ring, ItemStack item) {
      TheringssmppluginMod.Ring[] line = lineOf(ring);
      if (line != null) {
         for (int i = 0; i < line.length; i++) {
            if (line[i] == ring) {
               return i;
            }
         }
      }

      if (item != null && item.hasItemMeta() && this.levelKey != null) {
         Integer stored = (Integer)item.getItemMeta().getPersistentDataContainer().get(this.levelKey, PersistentDataType.INTEGER);
         return stored == null ? 0 : Math.max(0, Math.min(4, stored));
      } else {
         return 0;
      }
   }

   private ItemStack shifted(TheringssmppluginMod.Ring ring, ItemStack item, int delta) {
      int next = this.levelOf(ring, item) + delta;
      if (next >= 0 && next <= 4) {
         TheringssmppluginMod.Ring[] line = lineOf(ring);
         if (line != null) {
            return this.createRing(line[next], 0);
         } else {
            return EXTRA_RINGS.contains(ring) ? null : this.createRing(ring, next);
         }
      } else {
         return null;
      }
   }

   private boolean isAdmin(CommandSender var1) {
      return var1.isOp();
   }

   private boolean canMod(CommandSender sender) {
      return sender.isOp() || sender.hasPermission("theringssmpplugin.mod");
   }

   private boolean cmdModMenu(CommandSender sender, String[] args) {
      if (sender instanceof Player mod) {
         if (!this.canMod(mod)) {
            mod.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
            return true;
         } else {
            TheringssmppluginMod.ModMenu menu = new TheringssmppluginMod.ModMenu();
            if (args.length >= 1) {
               Player named = Bukkit.getPlayerExact(args[0]);
               if (named != null) {
                  menu.target = named.getUniqueId();
                  menu.view = TheringssmppluginMod.MenuView.PLAYER;
               }
            }

            menu.inventory = Bukkit.createInventory(menu, 54, Component.text("Rings Mod Menu"));
            this.renderMenu(mod, menu);
            mod.openInventory(menu.inventory);
            return true;
         }
      } else {
         sender.sendMessage(Component.text("Only players can open the menu.", NamedTextColor.RED));
         return true;
      }
   }

   private ItemStack icon(Material material, String name, TextColor color, boolean glow, String... lore) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
      List<Component> lines = new ArrayList<>();

      for (String line : lore) {
         lines.add(this.plain(line, NamedTextColor.GRAY));
      }

      if (!lines.isEmpty()) {
         meta.lore(lines);
      }

      if (glow) {
         meta.setEnchantmentGlintOverride(true);
      }

      item.setItemMeta(meta);
      return item;
   }

   private ItemStack withExtraLore(ItemStack item, String... lines) {
      ItemStack copy = item.clone();
      ItemMeta meta = copy.getItemMeta();
      List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
      lore.add(Component.empty());

      for (String line : lines) {
         lore.add(this.plain(line, NamedTextColor.YELLOW));
      }

      meta.lore(lore);
      copy.setItemMeta(meta);
      return copy;
   }

   private ItemStack playerHead(Player target, String... lore) {
      ItemStack head = this.icon(Material.PLAYER_HEAD, target.getName(), NamedTextColor.WHITE, false, lore);
      SkullMeta skull = (SkullMeta)head.getItemMeta();
      skull.setOwningPlayer(target);
      head.setItemMeta(skull);
      return head;
   }

   private List<Integer> ringSlots(Player target) {
      List<Integer> slots = new ArrayList<>();
      ItemStack[] contents = target.getInventory().getContents();

      for (int i = 0; i < contents.length; i++) {
         if (this.ringOf(contents[i]) != null) {
            slots.add(i);
         }
      }

      return slots;
   }

   private String ringNames(Player target) {
      List<String> names = new ArrayList<>();

      for (int slot : this.ringSlots(target)) {
         names.add(this.ringOf(target.getInventory().getItem(slot)).displayName);
      }

      return names.isEmpty() ? "no rings" : String.join(", ", names);
   }

   private void giveRing(Player target, TheringssmppluginMod.Ring ring, int amount, int level) {
      for (int i = 0; i < amount; i++) {
         Map<Integer, ItemStack> leftover = target.getInventory().addItem(new ItemStack[]{this.createRing(ring, level)});

         for (ItemStack stack : leftover.values()) {
            target.getWorld().dropItemNaturally(target.getLocation(), stack);
         }
      }

      this.refreshRings(target);
   }

   private void handOver(Player mod, ItemStack item) {
      Map<Integer, ItemStack> leftover = mod.getInventory().addItem(new ItemStack[]{item});

      for (ItemStack stack : leftover.values()) {
         mod.getWorld().dropItemNaturally(mod.getLocation(), stack);
      }
   }

   private boolean settingsOpen(TheringssmppluginMod.ModMenu menu) {
      return menu.view == TheringssmppluginMod.MenuView.SETTINGS
         || menu.view == TheringssmppluginMod.MenuView.SET_RING
         || menu.view == TheringssmppluginMod.MenuView.SET_ABILITY;
   }

   private List<TheringssmppluginMod.Ring> allRings() {
      List<TheringssmppluginMod.Ring> list = new ArrayList<>(normalRings());

      for (TheringssmppluginMod.Ring ring : EXTRA_RINGS) {
         if (!list.contains(ring)) {
            list.add(ring);
         }
      }

      return list;
   }

   private static String mult(double value) {
      return num(value) + "x";
   }

   private static String hearts(double value) {
      return num(value) + (value == 1.0 ? " heart" : " hearts");
   }

   private static double stepNum(double value, double delta, double max) {
      return Math.max(0.0, Math.min(max, Math.round((value + delta) * 100.0) / 100.0));
   }

   private static String pct(double value) {
      return Math.round(value * 100.0) + "%";
   }

   private static String onOff(boolean on) {
      return on ? "ON" : "OFF";
   }

   private static double stepMult(double value, double delta) {
      return Math.max(0.0, Math.min(100.0, Math.round((value + delta) * 100.0) / 100.0));
   }

   private void renderSettings(Inventory inv) {
      inv.setItem(
         11,
         this.icon(
            Material.IRON_SWORD,
            "Global damage: " + pct(this.globalDamage),
            NamedTextColor.RED,
            false,
            "Percent of the damage of every ring ability (100% = normal)",
            "Each move's own damage is set on its page",
            "Left-click +10%, right-click -10%",
            "Shift: 50% steps"
         )
      );
      inv.setItem(
         13,
         this.icon(
            Material.CLOCK,
            "Global cooldown: " + pct(this.globalCooldown),
            NamedTextColor.AQUA,
            false,
            "Percent of every ability cooldown (100% = normal, 50% = half)",
            "Each move's own cooldown is set on its page",
            "Left-click +10%, right-click -10%",
            "Shift: 50% steps"
         )
      );
      inv.setItem(
         15,
         this.icon(
            Material.GLOWSTONE_DUST,
            "Global duration: " + pct(this.globalDuration),
            NamedTextColor.YELLOW,
            false,
            "Percent of how long every ability lasts (100% = normal)",
            "Left-click +10%, right-click -10%",
            "Shift: 50% steps"
         )
      );
      StringBuilder levelsText = new StringBuilder();

      for (int i = 0; i < this.energyCooldownReduction.length; i++) {
         levelsText.append(i > 0 ? ", " : "").append(i + 1).append(" = ").append(num(this.energyCooldownReduction[i])).append("%");
      }

      inv.setItem(
         14,
         this.icon(
            Material.ECHO_SHARD,
            "Energy level cooldown reduction",
            NamedTextColor.AQUA,
            false,
            "Level: " + levelsText,
            "Applies to every cooldown of the ring's owner",
            "Also in config.yml: ringsettings.energy.max-stack (" + this.energyMaxStack + ")",
            "drop-on-death (" + onOff(this.energyDropOnDeath) + ") and drop-amount (" + this.energyDropAmount + ")",
            "Edit ringsettings.energy.cooldown-reduction in",
            "config.yml, then click Reload rings"
         )
      );
      inv.setItem(
         16,
         this.icon(
            Material.FIREWORK_STAR,
            "Particle intensity: " + pct(this.particleIntensity),
            NamedTextColor.LIGHT_PURPLE,
            false,
            "How many particles abilities spawn (100% = full effects)",
            "Lower it for less clutter and less lag",
            "Left-click +10%, right-click -10%",
            "Shift: 25% steps, 0% turns particles off"
         )
      );
      inv.setItem(
         10,
         this.icon(
            this.liteFx ? Material.LIME_DYE : Material.GRAY_DYE,
            "Lite effects: " + onOff(this.liteFx),
            NamedTextColor.GREEN,
            false,
            "On: hits and casts use sounds, glowing block shockwaves,",
            "boss bar timers and titles instead of big particle bursts",
            "Off: the old particle-heavy hit and cast effects",
            "Click to toggle"
         )
      );
      inv.setItem(
         12,
         this.icon(
            Material.BLAZE_POWDER,
            "Particle cap: " + this.particleCap + " per effect",
            NamedTextColor.GOLD,
            false,
            "No single effect can spawn more particles than this",
            "Lower = less lag on busy fights (default 32)",
            "Left-click +4, right-click -4",
            "Shift: 16 steps"
         )
      );
      inv.setItem(
         9,
         this.icon(
            Material.LECTERN, "Reload rings", NamedTextColor.GREEN, false, "Re-reads the settings from config.yml and", "rebuilds every online player's rings"
         )
      );
      inv.setItem(17, this.icon(Material.TNT, "Reset EVERYTHING", NamedTextColor.RED, false, "Shift-click to reset every setting to the defaults"));
      List<TheringssmppluginMod.Ring> rings = this.allRings();

      for (int i = 0; i < rings.size() && i < 27; i++) {
         TheringssmppluginMod.Ring ring = rings.get(i);
         boolean on = !this.disabledRings.contains(ring);
         ItemStack item = this.ringIcon(ring);
         ItemMeta meta = item.getItemMeta();
         meta.displayName(Component.text(ring.displayName, ring.color).decoration(TextDecoration.ITALIC, false));
         meta.lore(
            List.of(
               this.plain("Ring: " + onOff(on), on ? NamedTextColor.GREEN : NamedTextColor.RED),
               this.plain(ABILITIES.get(ring).size() + " abilities", NamedTextColor.GRAY),
               this.plain("Click to configure", NamedTextColor.YELLOW)
            )
         );
         item.setItemMeta(meta);
         inv.setItem(18 + i, item);
      }
   }

   private void renderSetRing(Inventory inv, TheringssmppluginMod.ModMenu menu) {
      TheringssmppluginMod.Ring ring = menu.setRing;
      if (ring == null) {
         menu.view = TheringssmppluginMod.MenuView.SETTINGS;
         this.renderSettings(inv);
      } else {
         boolean on = !this.disabledRings.contains(ring);
         inv.setItem(9, this.icon(Material.ARROW, "Back", NamedTextColor.YELLOW, false));
         inv.setItem(
            13,
            this.icon(
               on ? Material.LIME_DYE : Material.GRAY_DYE,
               ring.displayName + ": " + onOff(on),
               ring.color,
               on,
               "Click to turn the whole ring on or off",
               "Off: its abilities and passives stop working"
            )
         );
         List<TheringssmppluginMod.Ability> list = ABILITIES.get(ring);

         for (int i = 0; i < list.size() && i < 27; i++) {
            TheringssmppluginMod.Ability a = list.get(i);
            TheringssmppluginMod.AbilitySettings set = this.st(a);
            inv.setItem(
               18 + i,
               this.icon(
                  set.enabled ? Material.PAPER : Material.BARRIER,
                  i + 1 + ". " + a.displayName,
                  ring.color,
                  set.enabled,
                  "Cooldown: "
                     + this.cooldownOf(a) / 1000.0
                     + "s  Damage: "
                     + (RingDamage.dealsDamage(this, a) ? hearts(this.heartsOf(a) * this.globalDamage) : "none")
                     + "  Duration: "
                     + mult(this.durMult(a)),
                  "Enabled: " + onOff(set.enabled),
                  "Left-click: edit",
                  "Right-click: move earlier",
                  "Shift + right-click: move later"
               )
            );
         }

         List<TheringssmppluginMod.MoveParam> rps = RING_PARAMS.getOrDefault(ring, List.of());

         for (int i = 0; i < rps.size() && i < 9; i++) {
            TheringssmppluginMod.MoveParam mp = rps.get(i);
            inv.setItem(
               45 + i,
               this.icon(
                  Material.COMPARATOR,
                  mp.label() + ": " + num(this.ringParam(ring, mp.key(), mp.def())),
                  NamedTextColor.GOLD,
                  false,
                  "Ring setting (passives)",
                  "Default: " + num(mp.def()),
                  "Left-click +" + num(mp.step()) + ", right-click -" + num(mp.step()),
                  "Shift: 5x steps"
               )
            );
         }
      }
   }

   private void renderSetAbility(Inventory inv, TheringssmppluginMod.ModMenu menu) {
      TheringssmppluginMod.Ability a = menu.setAbility;
      if (a == null) {
         menu.view = TheringssmppluginMod.MenuView.SETTINGS;
         this.renderSettings(inv);
      } else {
         TheringssmppluginMod.AbilitySettings set = this.st(a);
         TheringssmppluginMod.Ring ring = a.ring;
         inv.setItem(9, this.icon(Material.ARROW, "Back to " + ring.displayName, NamedTextColor.YELLOW, false));
         inv.setItem(13, this.icon(Material.PAPER, a.displayName, ring.color, true, a.description));
         inv.setItem(
            19,
            this.icon(
               set.enabled ? Material.LIME_DYE : Material.GRAY_DYE,
               "Enabled: " + onOff(set.enabled),
               NamedTextColor.GREEN,
               false,
               "Click to turn this ability on or off"
            )
         );
         inv.setItem(
            21,
            this.icon(
               Material.CLOCK,
               "Cooldown: " + this.cooldownOf(a) / 1000.0 + "s",
               NamedTextColor.AQUA,
               false,
               "Default: " + a.cooldownMs / 1000.0 + "s",
               "Left-click +1s, right-click -1s",
               "Shift: 10s steps"
            )
         );
         if (RingDamage.dealsDamage(this, a)) {
            inv.setItem(
               23,
               this.icon(
                  Material.IRON_SWORD,
                  "Damage: " + hearts(this.heartsOf(a)),
                  NamedTextColor.RED,
                  false,
                  "Exact hearts this ability deals per hit (stock " + hearts(RingDamage.defaultHearts(this, a)) + ")",
                  "Actual hit: " + hearts(this.heartsOf(a) * this.globalDamage) + " after the global damage (" + pct(this.globalDamage) + ")",
                  "Left-click +0.5, right-click -0.5",
                  "Shift: 2 heart steps"
               )
            );
         } else {
            inv.setItem(
               23,
               this.icon(
                  Material.WOODEN_SWORD,
                  "Damage: none",
                  NamedTextColor.GRAY,
                  false,
                  "This ability doesn't deal direct damage",
                  "Use the settings below to tune it"
               )
            );
         }
         inv.setItem(
            25,
            this.icon(
               Material.GLOWSTONE_DUST,
               "Duration: " + mult(set.duration),
               NamedTextColor.YELLOW,
               false,
               "Multiplier on how long it lasts (global " + pct(this.globalDuration) + ")",
               "Left-click +0.1, right-click -0.1",
               "Shift: 0.5 steps"
            )
         );
         List<TheringssmppluginMod.MoveParam> mps = MOVE_PARAMS.getOrDefault(a, List.of());

         for (int i = 0; i < mps.size() && i < 7; i++) {
            TheringssmppluginMod.MoveParam mp = mps.get(i);
            inv.setItem(
               28 + i,
               this.icon(
                  Material.COMPARATOR,
                  mp.label() + ": " + num(this.param(a, mp.key(), mp.def())),
                  NamedTextColor.GOLD,
                  false,
                  "Default: " + num(mp.def()),
                  "Left-click +" + num(mp.step()) + ", right-click -" + num(mp.step()),
                  "Shift: 5x steps"
               )
            );
         }

         inv.setItem(37, this.icon(Material.SPECTRAL_ARROW, "Move earlier", NamedTextColor.GOLD, false, "Swap with the ability before it"));
         inv.setItem(39, this.icon(Material.TNT, "Reset this ability", NamedTextColor.RED, false, "Back to the default settings"));
         inv.setItem(43, this.icon(Material.SPECTRAL_ARROW, "Move later", NamedTextColor.GOLD, false, "Swap with the ability after it"));
      }
   }

   private int reloadRings() {
      this.reloadConfig();
      this.loadRingSettings();
      int rebuilt = 0;

      for (Player online : Bukkit.getOnlinePlayers()) {
         PlayerInventory pinv = online.getInventory();

         for (int i = 0; i < pinv.getSize(); i++) {
            ItemStack item = pinv.getItem(i);
            TheringssmppluginMod.Ring ring = item == null ? null : this.ringOf(item);
            if (ring != null) {
               pinv.setItem(i, this.createRing(ring, this.levelOf(ring, item)));
               rebuilt++;
            }
         }

         this.refreshRings(online);
      }

      return rebuilt;
   }

   private void moveAbility(TheringssmppluginMod.Ability a, int delta) {
      List<TheringssmppluginMod.Ability> list = ABILITIES.get(a.ring);
      int i = list.indexOf(a);
      int j = i + delta;
      if (i >= 0 && j >= 0 && j < list.size()) {
         Collections.swap(list, i, j);
      }
   }

   private void clickSettings(Player mod, TheringssmppluginMod.ModMenu menu, int slot, boolean shift) {
      boolean right = menu.rightClick;
      switch (menu.view) {
         case SETTINGS: {
            double step = shift ? 0.5 : 0.1;
            double delta = right ? -step : step;
            switch (slot) {
               case 9:
                  int rebuilt = this.reloadRings();
                  mod.sendMessage(Component.text("Reloaded the ring settings and rebuilt " + rebuilt + " ring item(s).", NamedTextColor.GREEN));
                  return;
               case 10:
                  this.liteFx = !this.liteFx;
                  break;
               case 12:
                  this.particleCap = Math.max(4, Math.min(500, this.particleCap + (right ? -1 : 1) * (shift ? 16 : 4)));
                  break;
               case 14:
               default:
                  List<TheringssmppluginMod.Ring> rings = this.allRings();
                  int indexx = slot - 18;
                  if (indexx >= 0 && indexx < rings.size() && indexx < 27) {
                     menu.setRing = rings.get(indexx);
                     menu.view = TheringssmppluginMod.MenuView.SET_RING;
                     return;
                  }

                  return;
               case 11:
                  this.globalDamage = stepMult(this.globalDamage, delta);
                  break;
               case 13:
                  this.globalCooldown = stepMult(this.globalCooldown, delta);
                  break;
               case 15:
                  this.globalDuration = stepMult(this.globalDuration, delta);
                  break;
               case 16:
                  this.particleIntensity = Math.max(
                     0.0, Math.min(1.0, Math.round((this.particleIntensity + (right ? -1 : 1) * (shift ? 0.25 : 0.1)) * 100.0) / 100.0)
                  );
                  break;
               case 17:
                  if (!shift) {
                     mod.sendMessage(Component.text("Shift-click to reset every setting.", NamedTextColor.YELLOW));
                     return;
                  }

                  this.globalDamage = this.globalCooldown = this.globalDuration = 1.0;
                  this.particleIntensity = 1.0;
                  this.liteFx = true;
                  this.particleCap = 32;
                  this.energyCooldownReduction = (double[])DEFAULT_ENERGY_COOLDOWN_REDUCTION.clone();
                  this.energyMaxStack = 16;
                  this.energyDropOnDeath = true;
                  this.energyDropAmount = 1;
                  this.disabledRings.clear();
                  this.abilitySettings.clear();
                  this.moveValues.clear();

                  for (TheringssmppluginMod.Ring ringx : TheringssmppluginMod.Ring.values()) {
                     ABILITIES.get(ringx).sort(Comparator.comparingInt(x -> x.slot));
                  }

                  mod.sendMessage(Component.text("Every ring setting is back to the defaults.", NamedTextColor.YELLOW));
            }

            this.saveRingSettings();
            break;
         }
         case SET_RING: {
            TheringssmppluginMod.Ring ring = menu.setRing;
            if (ring == null) {
               return;
            }

            if (slot == 9) {
               menu.view = TheringssmppluginMod.MenuView.SETTINGS;
               return;
            }

            if (slot == 13) {
               if (!this.disabledRings.remove(ring)) {
                  this.disabledRings.add(ring);
               }

               this.saveRingSettings();
               return;
            }

            if (slot >= 45 && slot <= 53) {
               List<TheringssmppluginMod.MoveParam> rps = RING_PARAMS.getOrDefault(ring, List.of());
               int pi = slot - 45;
               if (pi >= rps.size()) {
                  return;
               }

               TheringssmppluginMod.MoveParam mp = rps.get(pi);
               double stepSize = mp.step() * (shift ? 5 : 1) * (right ? -1 : 1);
               double now = this.ringParam(ring, mp.key(), mp.def());
               this.moveValues
                  .put("RING." + ring.name() + "." + mp.key(), Math.max(mp.min(), Math.min(mp.max(), Math.round((now + stepSize) * 1000.0) / 1000.0)));
               this.saveRingSettings();
               return;
            }

            List<TheringssmppluginMod.Ability> list = ABILITIES.get(ring);
            int index = slot - 18;
            if (index < 0 || index >= list.size() || index >= 27) {
               return;
            }

            TheringssmppluginMod.Ability a = list.get(index);
            if (!right) {
               menu.setAbility = a;
               menu.view = TheringssmppluginMod.MenuView.SET_ABILITY;
               return;
            }

            this.moveAbility(a, shift ? 1 : -1);
            this.saveRingSettings();
            break;
         }
         case SET_ABILITY: {
            TheringssmppluginMod.Ability a = menu.setAbility;
            if (a == null) {
               return;
            }

            TheringssmppluginMod.AbilitySettings set = this.st(a);
            double step = shift ? 0.5 : 0.1;
            double delta = right ? -step : step;
            switch (slot) {
               case 9:
                  menu.view = TheringssmppluginMod.MenuView.SET_RING;
                  menu.setRing = a.ring;
                  return;
               case 19:
                  set.enabled = !set.enabled;
                  break;
               case 21:
                  long base = set.cooldownMs >= 0L ? set.cooldownMs : a.cooldownMs;
                  long change = (shift ? 10000L : 1000L) * (right ? -1 : 1);
                  set.cooldownMs = Math.max(0L, Math.min(3600000L, base + change));
                  break;
               case 23:
                  if (!RingDamage.dealsDamage(this, a)) {
                     return;
                  }

                  set.damage = stepNum(this.heartsOf(a), (right ? -1 : 1) * (shift ? 2.0 : 0.5), 100.0);
                  break;
               case 25:
                  set.duration = Math.max(0.1, stepMult(set.duration, delta));
                  break;
               case 37:
                  this.moveAbility(a, -1);
                  break;
               case 39:
                  this.abilitySettings.put(a, new TheringssmppluginMod.AbilitySettings());

                  for (TheringssmppluginMod.MoveParam mp : MOVE_PARAMS.getOrDefault(a, List.of())) {
                     this.moveValues.remove(a.name() + "." + mp.key());
                  }
                  break;
               case 43:
                  this.moveAbility(a, 1);
                  break;
               default:
                  List<TheringssmppluginMod.MoveParam> mps = MOVE_PARAMS.getOrDefault(a, List.of());
                  int pi = slot - 28;
                  if (pi < 0 || pi >= mps.size() || pi >= 7) {
                     return;
                  }

                  TheringssmppluginMod.MoveParam mp = mps.get(pi);
                  double stepSize = mp.step() * (shift ? 5 : 1) * (right ? -1 : 1);
                  double now = this.param(a, mp.key(), mp.def());
                  double changed = Math.max(mp.min(), Math.min(mp.max(), Math.round((now + stepSize) * 1000.0) / 1000.0));
                  this.moveValues.put(a.name() + "." + mp.key(), changed);
            }

            this.saveRingSettings();
         }
      }
   }

   private Player menuTarget(TheringssmppluginMod.ModMenu menu) {
      return menu.target == null ? null : Bukkit.getPlayer(menu.target);
   }

   private void renderMenu(Player mod, TheringssmppluginMod.ModMenu menu) {
      Inventory inv = menu.inventory;
      inv.clear();
      Player target = this.menuTarget(menu);
      if ((menu.view == TheringssmppluginMod.MenuView.PLAYER || menu.view == TheringssmppluginMod.MenuView.ACTION) && target == null) {
         menu.view = TheringssmppluginMod.MenuView.PLAYERS;
         menu.target = null;
      }

      ItemStack pane = this.icon(Material.GRAY_STAINED_GLASS_PANE, " ", NamedTextColor.GRAY, false);

      for (int i = 0; i < 9; i++) {
         inv.setItem(i, pane);
      }

      boolean onPlayers = menu.view == TheringssmppluginMod.MenuView.PLAYERS
         || menu.view == TheringssmppluginMod.MenuView.PLAYER
         || menu.view == TheringssmppluginMod.MenuView.ACTION;
      inv.setItem(1, this.icon(Material.PLAYER_HEAD, "Players", NamedTextColor.WHITE, onPlayers, "See, manage and edit every player's rings"));
      inv.setItem(
         3, this.icon(Material.AMETHYST_SHARD, "Rings", NamedTextColor.LIGHT_PURPLE, menu.view == TheringssmppluginMod.MenuView.RINGS, "Grab any normal ring")
      );
      inv.setItem(
         4,
         this.icon(
            Material.NETHER_STAR, "Extra Rings", NamedTextColor.GOLD, menu.view == TheringssmppluginMod.MenuView.EXTRAS, "Pomni and Psychic rings"
         )
      );
      inv.setItem(
         5,
         this.icon(Material.NETHERITE_AXE, "Extra Items", NamedTextColor.DARK_RED, menu.view == TheringssmppluginMod.MenuView.ITEMS, "Custom armor and weapons")
      );
      inv.setItem(7, this.icon(Material.COMPARATOR, "Tools", NamedTextColor.AQUA, menu.view == TheringssmppluginMod.MenuView.TOOLS, "Moderator extras"));
      inv.setItem(
         8, this.icon(Material.REPEATER, "Settings", NamedTextColor.GRAY, this.settingsOpen(menu), "Control every ring: cooldowns, damage, duration, order")
      );
      switch (menu.view) {
         case PLAYERS:
            this.renderPlayers(inv, menu);
            break;
         case PLAYER:
            this.renderPlayer(inv, menu, target);
            break;
         case ACTION:
            this.renderAction(inv, menu, target);
            break;
         case RINGS:
         case EXTRAS:
            this.renderPicker(inv, menu, target);
            break;
         case ITEMS:
            this.renderItems(inv);
            break;
         case TOOLS:
            this.renderTools(inv);
            break;
         case SETTINGS:
            this.renderSettings(inv);
            break;
         case SET_RING:
            this.renderSetRing(inv, menu);
            break;
         case SET_ABILITY:
            this.renderSetAbility(inv, menu);
            break;
         case COMMANDS:
            this.renderToggles(inv);
            break;
         case RECIPES:
            this.renderRecipes(inv);
      }
   }

   private List<Player> sortedPlayers() {
      List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
      players.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
      return players;
   }

   private void renderPlayers(Inventory inv, TheringssmppluginMod.ModMenu menu) {
      List<Player> players = this.sortedPlayers();
      int pages = Math.max(1, (players.size() + 35) / 36);
      menu.page = Math.max(0, Math.min(menu.page, pages - 1));

      for (int i = 0; i < 36; i++) {
         int index = menu.page * 36 + i;
         if (index >= players.size()) {
            break;
         }

         Player p = players.get(index);
         inv.setItem(9 + i, this.playerHead(p, "Rings: " + this.ringNames(p), "Click to manage"));
      }

      if (menu.page > 0) {
         inv.setItem(45, this.icon(Material.ARROW, "Previous page", NamedTextColor.YELLOW, false));
      }

      inv.setItem(49, this.icon(Material.PAPER, "Page " + (menu.page + 1) + "/" + pages + "  -  " + players.size() + " online", NamedTextColor.WHITE, false));
      if (menu.page < pages - 1) {
         inv.setItem(53, this.icon(Material.ARROW, "Next page", NamedTextColor.YELLOW, false));
      }
   }

   private void renderPlayer(Inventory inv, TheringssmppluginMod.ModMenu menu, Player target) {
      inv.setItem(
         13,
         this.playerHead(
            target,
            "Health: " + (int)Math.ceil(target.getHealth()) + "  Food: " + target.getFoodLevel(),
            "Gamemode: " + target.getGameMode().name().toLowerCase() + "  World: " + target.getWorld().getName(),
            "Rings: " + this.ringNames(target)
         )
      );
      List<Integer> slots = this.ringSlots(target);

      for (int i = 0; i < slots.size() && i < 18; i++) {
         inv.setItem(18 + i, this.withExtraLore(target.getInventory().getItem(slots.get(i)), "Click to edit this ring"));
      }

      if (slots.isEmpty()) {
         inv.setItem(22, this.icon(Material.BARRIER, "No rings", NamedTextColor.RED, false, "Use the buttons below to give one"));
      }

      inv.setItem(36, this.icon(Material.AMETHYST_SHARD, "Give a ring", NamedTextColor.LIGHT_PURPLE, false, "Pick from the normal rings"));
      inv.setItem(37, this.icon(Material.NETHER_STAR, "Give an extra ring", NamedTextColor.GOLD, false, "Pick from the extra rings"));
      inv.setItem(38, this.icon(Material.TNT, "Take ALL rings", NamedTextColor.RED, false, "Shift-click: moves every ring to you"));
      inv.setItem(39, this.icon(Material.CLOCK, "Clear cooldowns", NamedTextColor.AQUA, false));
      inv.setItem(40, this.icon(Material.GOLDEN_APPLE, "Heal and feed", NamedTextColor.GREEN, false));
      inv.setItem(41, this.icon(Material.ENDER_PEARL, "Teleport to them", NamedTextColor.DARK_AQUA, false));
      inv.setItem(42, this.icon(Material.ENDER_EYE, "Bring them to you", NamedTextColor.DARK_AQUA, false));
      inv.setItem(43, this.icon(Material.CHEST, "Open their inventory", NamedTextColor.GOLD, false));
      boolean off = this.noCooldown.contains(target.getUniqueId());
      inv.setItem(
         44,
         this.icon(
            off ? Material.LIME_CONCRETE : Material.RED_CONCRETE,
            "Cooldowns: " + (off ? "OFF (0.1s)" : "normal"),
            off ? NamedTextColor.GREEN : NamedTextColor.RED,
            off,
            "Click to turn their ability cooldowns " + (off ? "back on" : "off (0.1 seconds)")
         )
      );
      inv.setItem(45, this.icon(Material.ARROW, "Back to players", NamedTextColor.YELLOW, false));
      inv.setItem(
         47,
         this.icon(
            Material.NETHER_STAR, "Reroll their ring", NamedTextColor.LIGHT_PURPLE, false, "Turns their ring into a different random one", "(keeps the level)"
         )
      );
   }

   private void renderAction(Inventory inv, TheringssmppluginMod.ModMenu menu, Player target) {
      ItemStack current = target.getInventory().getItem(menu.ringSlot);
      TheringssmppluginMod.Ring ring = this.ringOf(current);
      if (ring == null) {
         menu.view = TheringssmppluginMod.MenuView.PLAYER;
         this.renderPlayer(inv, menu, target);
      } else {
         int level = this.levelOf(ring, current);
         inv.setItem(13, current.clone());
         inv.setItem(
            22, this.icon(Material.PLAYER_HEAD, target.getName() + "'s " + ring.displayName, NamedTextColor.WHITE, false, "Level " + (level + 1) + "/5")
         );
         inv.setItem(29, this.icon(Material.HOPPER, "Take", NamedTextColor.GOLD, false, "Moves the ring to your inventory"));
         inv.setItem(30, this.icon(Material.CHEST_MINECART, "Copy to me", NamedTextColor.YELLOW, false, "They keep theirs"));
         boolean canMove = EXTRA_RINGS.contains(ring) ? lineOf(ring) != null : true;
         inv.setItem(
            31,
            this.icon(
               Material.LIME_DYE,
               "Upgrade",
               NamedTextColor.GREEN,
               false,
               !canMove ? "This ring has no levels" : (level >= 4 ? "Already at the top level" : "Level " + (level + 1) + " -> " + (level + 2))
            )
         );
         inv.setItem(
            32,
            this.icon(
               Material.RED_DYE,
               "Downgrade",
               NamedTextColor.RED,
               false,
               !canMove ? "This ring has no levels" : (level <= 0 ? "Already at the lowest level" : "Level " + (level + 1) + " -> " + level)
            )
         );
         inv.setItem(33, this.icon(Material.COMPARATOR, "Swap", NamedTextColor.AQUA, false, "Replace it with a different ring"));
         inv.setItem(34, this.icon(Material.BARRIER, "Delete", NamedTextColor.DARK_RED, false, "Shift-click to destroy the ring"));
         inv.setItem(45, this.icon(Material.ARROW, "Back", NamedTextColor.YELLOW, false));
      }
   }

   private List<TheringssmppluginMod.Ring> pickerRings(TheringssmppluginMod.ModMenu menu) {
      return (List<TheringssmppluginMod.Ring>)(menu.view == TheringssmppluginMod.MenuView.EXTRAS ? new ArrayList<>(EXTRA_RINGS) : normalRings());
   }

   private void renderPicker(Inventory inv, TheringssmppluginMod.ModMenu menu, Player target) {
      if (menu.target != null && target == null) {
         menu.target = null;
      }

      boolean extras = menu.view == TheringssmppluginMod.MenuView.EXTRAS;
      List<TheringssmppluginMod.Ring> rings = this.pickerRings(menu);
      String who = menu.swapping ? "Click a ring to swap it in" : (target == null ? "Giving to: you" : "Giving to: " + target.getName());

      for (int i = 0; i < rings.size() && i < 36; i++) {
         TheringssmppluginMod.Ring ring = rings.get(i);
         ItemStack shown = this.createRing(ring, menu.giveLevel);
         inv.setItem(9 + i, menu.swapping ? this.withExtraLore(shown, "Click to swap") : this.withExtraLore(shown, "Left-click: give 1", "Shift-click: give 5"));
      }

      inv.setItem(45, this.icon(Material.ARROW, "Back", NamedTextColor.YELLOW, false));
      if (!extras && !menu.swapping) {
         inv.setItem(
            47,
            this.icon(
               Material.EXPERIENCE_BOTTLE,
               "Give at level " + (menu.giveLevel + 1) + "/5",
               NamedTextColor.GREEN,
               false,
               "Click to change the level new rings are given at"
            )
         );
      }

      inv.setItem(
         49,
         this.icon(
            menu.target == null ? Material.PLAYER_HEAD : Material.NAME_TAG,
            who,
            NamedTextColor.WHITE,
            false,
            menu.target != null && !menu.swapping ? "Click to give to yourself instead" : ""
         )
      );
      if (!menu.swapping) {
         inv.setItem(51, this.icon(Material.CHEST, extras ? "Give one of every extra ring" : "Give one of every ring", NamedTextColor.GOLD, false));
      }
   }

   private void renderTools(Inventory inv) {
      inv.setItem(21, this.icon(Material.CLOCK, "Clear everyone's cooldowns", NamedTextColor.AQUA, false));
      inv.setItem(22, this.icon(Material.COMPASS, "Refresh ring cache", NamedTextColor.YELLOW, false, "Re-scans every player's inventory for rings"));
      inv.setItem(23, this.icon(Material.AMETHYST_SHARD, "Give me every ring", NamedTextColor.LIGHT_PURPLE, false));
      inv.setItem(24, this.icon(Material.NETHER_STAR, "Give me every extra ring", NamedTextColor.GOLD, false));
      inv.setItem(29, this.icon(Material.TNT, "Remove all my rings", NamedTextColor.RED, false, "Shift-click to confirm"));
      inv.setItem(30, this.icon(Material.WRITABLE_BOOK, "Ring report in chat", NamedTextColor.WHITE, false, "Lists who holds which rings"));
      inv.setItem(31, this.icon(Material.GRASS_BLOCK, "Toggle my creative mode", NamedTextColor.GREEN, false));
      ItemStack energyButton = this.icon(
         Material.ECHO_SHARD,
         "Give me 1 energy",
         NamedTextColor.AQUA,
         false,
         "Right-click it on a ring to level the ring up",
         "Shift-click to get a full stack of 16"
      );
      ItemMeta energyMeta = energyButton.getItemMeta();
      energyMeta.setItemModel(new NamespacedKey("theringssmp", "energy_vial"));
      energyButton.setItemMeta(energyMeta);
      inv.setItem(32, energyButton);
      inv.setItem(
         25,
         this.icon(
            Material.NETHER_STAR,
            "Reroll EVERYONE's ring",
            NamedTextColor.LIGHT_PURPLE,
            false,
            "Turns every online player's ring into a",
            "different random one (keeps levels)",
            "Shift-click to confirm"
         )
      );
      inv.setItem(
         34,
         this.icon(
            Material.LEVER,
            "Commands and toggles",
            NamedTextColor.GOLD,
            false,
            "Turn features and every command on or off",
            "(offhand-only rings, soulbound, surfing, /ely, ...)"
         )
      );
      inv.setItem(
         35, this.icon(Material.CRAFTING_TABLE, "Recipes", NamedTextColor.GREEN, false, "Edit the crafting recipes of Energy", "and the Ring Reroller in game")
      );
      inv.setItem(
         33,
         this.icon(
            Material.BARRIER,
            "Stop all active moves",
            NamedTextColor.RED,
            false,
            "Ends every move that is running right now:",
            "Ice Age, Timeout, Tornado, The World, Haunt...",
            "and puts the world back. Passives are untouched.",
            "Shift-click to confirm"
         )
      );
   }

   private ItemStack cycloneWingsItem() {
      ItemStack wings = new ItemStack(Material.ELYTRA);
      ItemMeta meta = wings.getItemMeta();
      meta.displayName(
         Component.text("Cyclone Wings", TheringssmppluginMod.Ring.CYCLONE.color, new TextDecoration[]{TextDecoration.BOLD})
            .decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(List.of(this.plain("Permanent copy (the ability's wings fade)", NamedTextColor.GRAY)));
      meta.setUnbreakable(true);
      EquippableComponent worn = meta.getEquippable();
      worn.setSlot(EquipmentSlot.CHEST);
      worn.setModel(new NamespacedKey("theringssmp", "cyclone_wings"));
      meta.setEquippable(worn);
      meta.setGlider(true);
      wings.setItemMeta(meta);
      return wings;
   }

   private List<ItemStack> extraItems() {
      List<ItemStack> items = new ArrayList<>();
      items.add(this.createReroller());
      items.add(this.cycloneWingsItem());
      return items;
   }

   private void renderItems(Inventory inv) {
      List<ItemStack> items = this.extraItems();

      for (int i = 0; i < items.size() && i < 36; i++) {
         inv.setItem(9 + i, this.withExtraLore(items.get(i), "Click: give 1 to yourself"));
      }

      inv.setItem(45, this.icon(Material.ARROW, "Back to players", NamedTextColor.YELLOW, false));
      inv.setItem(
         49,
         this.icon(
            Material.PAPER,
            "Custom armor and weapons",
            NamedTextColor.WHITE,
            false,
            "The Reroller and Cyclone Wings"
         )
      );
      inv.setItem(51, this.icon(Material.CHEST, "Give me one of everything", NamedTextColor.GOLD, false));
   }

   private void clickItems(Player mod, int slot) {
      if (slot != 45) {
         List<ItemStack> items = this.extraItems();
         if (slot != 51) {
            int index = slot - 9;
            if (slot >= 9 && index < items.size()) {
               ItemStack given = items.get(index);
               this.handOver(mod, given);
               mod.sendMessage(Component.text("Gave you ", NamedTextColor.GOLD).append(given.displayName()));
            }
         } else {
            for (ItemStack item : items) {
               this.handOver(mod, item);
            }

            mod.sendMessage(Component.text("Gave you " + items.size() + " items.", NamedTextColor.GOLD));
         }
      }
   }

   @EventHandler
   public void onModMenuDrag(InventoryDragEvent event) {
      if (event.getInventory().getHolder() instanceof TheringssmppluginMod.ModMenu) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onModMenuClick(InventoryClickEvent event) {
      if (event.getInventory().getHolder() instanceof TheringssmppluginMod.ModMenu menu) {
         event.setCancelled(true);
         if (event.getWhoClicked() instanceof Player mod) {
            if (!this.canMod(mod)) {
               mod.closeInventory();
            } else if (event.getClickedInventory() == event.getInventory()) {
               ItemStack clicked = event.getCurrentItem();
               if (clicked != null && clicked.getType() != Material.AIR) {
                  menu.rightClick = event.isRightClick();
                  this.menuClick(mod, menu, event.getSlot(), event.isShiftClick());
                  if (mod.getOpenInventory().getTopInventory().getHolder() == menu) {
                     this.renderMenu(mod, menu);
                  }
               }
            }
         }
      }
   }

   private void menuClick(Player mod, TheringssmppluginMod.ModMenu menu, int slot, boolean shift) {
      mod.playSound(mod.getLocation(), Sound.UI_BUTTON_CLICK, 0.4F, 1.3F);
      if (slot == 1) {
         menu.view = TheringssmppluginMod.MenuView.PLAYERS;
         menu.target = null;
         menu.swapping = false;
      } else if (slot == 3 || slot == 4) {
         menu.view = slot == 3 ? TheringssmppluginMod.MenuView.RINGS : TheringssmppluginMod.MenuView.EXTRAS;
      } else if (slot == 5) {
         menu.view = TheringssmppluginMod.MenuView.ITEMS;
         menu.swapping = false;
      } else if (slot == 7) {
         menu.view = TheringssmppluginMod.MenuView.TOOLS;
         menu.target = null;
         menu.swapping = false;
      } else if (slot == 8) {
         menu.view = TheringssmppluginMod.MenuView.SETTINGS;
         menu.target = null;
         menu.swapping = false;
      } else if (this.settingsOpen(menu)) {
         this.clickSettings(mod, menu, slot, shift);
      } else {
         Player target = this.menuTarget(menu);
         switch (menu.view) {
            case PLAYERS:
               List<Player> players = this.sortedPlayers();
               if (slot == 45 && menu.page > 0) {
                  menu.page--;
               } else if (slot == 53) {
                  menu.page++;
               } else if (slot >= 9 && slot < 45) {
                  int index = menu.page * 36 + (slot - 9);
                  if (index < players.size()) {
                     menu.target = players.get(index).getUniqueId();
                     menu.view = TheringssmppluginMod.MenuView.PLAYER;
                  }
               }
               break;
            case PLAYER:
               this.clickPlayer(mod, menu, target, slot, shift);
               break;
            case ACTION:
               this.clickAction(mod, menu, target, slot, shift);
               break;
            case RINGS:
            case EXTRAS:
               this.clickPicker(mod, menu, target, slot, shift);
               break;
            case ITEMS:
               if (slot == 45) {
                  menu.view = TheringssmppluginMod.MenuView.PLAYERS;
                  menu.target = null;
               } else {
                  this.clickItems(mod, slot);
               }
               break;
            case TOOLS:
               this.clickTools(mod, menu, slot, shift);
            case SETTINGS:
            case SET_RING:
            case SET_ABILITY:
            default:
               break;
            case COMMANDS:
               this.clickToggles(mod, menu, slot);
               break;
            case RECIPES:
               this.clickRecipes(mod, menu, slot);
         }
      }
   }

   private void clickPlayer(Player mod, TheringssmppluginMod.ModMenu menu, Player target, int slot, boolean shift) {
      if (target != null) {
         if (slot == 47) {
            int rerolled = this.rerollPlayer(target);
            mod.sendMessage(Component.text("Rerolled " + rerolled + " ring(s) of " + target.getName() + ".", NamedTextColor.GOLD));
         } else {
            if (slot == 45) {
               menu.view = TheringssmppluginMod.MenuView.PLAYERS;
               menu.target = null;
            } else if (slot >= 18 && slot < 36) {
               List<Integer> slots = this.ringSlots(target);
               int index = slot - 18;
               if (index < slots.size()) {
                  menu.ringSlot = slots.get(index);
                  menu.view = TheringssmppluginMod.MenuView.ACTION;
               }
            } else if (slot == 36 || slot == 37) {
               menu.view = slot == 36 ? TheringssmppluginMod.MenuView.RINGS : TheringssmppluginMod.MenuView.EXTRAS;
               menu.swapping = false;
            } else if (slot == 38) {
               if (!shift) {
                  mod.sendMessage(Component.text("Shift-click to take every ring.", NamedTextColor.YELLOW));
                  return;
               }

               int taken = 0;

               for (int ringSlot : this.ringSlots(target)) {
                  this.handOver(mod, target.getInventory().getItem(ringSlot));
                  target.getInventory().setItem(ringSlot, null);
                  taken++;
               }

               this.refreshRings(target);
               mod.sendMessage(Component.text("Took " + taken + " ring(s) from " + target.getName() + ".", NamedTextColor.GOLD));
               if (taken > 0) {
                  target.sendMessage(Component.text("A moderator took your rings.", NamedTextColor.RED));
               }
            } else if (slot == 39) {
               this.cooldowns.remove(target.getUniqueId());
               mod.sendMessage(Component.text("Cleared " + target.getName() + "'s cooldowns.", NamedTextColor.AQUA));
            } else if (slot == 40) {
               this.healAndFeed(target);
               mod.sendMessage(Component.text("Healed " + target.getName() + ".", NamedTextColor.GREEN));
            } else if (slot == 41) {
               mod.teleport(target.getLocation());
               mod.closeInventory();
            } else if (slot == 42) {
               target.teleport(mod.getLocation());
               mod.sendMessage(Component.text("Brought " + target.getName() + " to you.", NamedTextColor.DARK_AQUA));
            } else if (slot == 43) {
               mod.openInventory(target.getInventory());
            } else if (slot == 44) {
               UUID id = target.getUniqueId();
               boolean nowOff = this.noCooldown.add(id);
               if (!nowOff) {
                  this.noCooldown.remove(id);
               }

               this.cooldowns.remove(id);
               mod.sendMessage(
                  Component.text(
                     target.getName() + "'s cooldowns are " + (nowOff ? "off (0.1s)." : "back to normal."),
                     nowOff ? NamedTextColor.GREEN : NamedTextColor.YELLOW
                  )
               );
               target.sendMessage(Component.text("A moderator turned your ability cooldowns " + (nowOff ? "off." : "back on."), NamedTextColor.YELLOW));
            }
         }
      }
   }

   private void healAndFeed(Player p) {
      AttributeInstance max = p.getAttribute(Attribute.MAX_HEALTH);
      p.setHealth(max == null ? 20.0 : max.getValue());
      p.setFoodLevel(20);
      p.setSaturation(20.0F);
   }

   private void clickAction(Player mod, TheringssmppluginMod.ModMenu menu, Player target, int slot, boolean shift) {
      if (target != null) {
         if (slot == 45) {
            menu.view = TheringssmppluginMod.MenuView.PLAYER;
         } else {
            ItemStack current = target.getInventory().getItem(menu.ringSlot);
            TheringssmppluginMod.Ring ring = this.ringOf(current);
            if (ring == null) {
               menu.view = TheringssmppluginMod.MenuView.PLAYER;
            } else {
               if (slot == 29) {
                  this.handOver(mod, current.clone());
                  target.getInventory().setItem(menu.ringSlot, null);
                  this.refreshRings(target);
                  mod.sendMessage(Component.text("Took " + target.getName() + "'s " + ring.displayName + ".", ring.color));
                  target.sendMessage(Component.text("A moderator took your " + ring.displayName + ".", NamedTextColor.RED));
                  menu.view = TheringssmppluginMod.MenuView.PLAYER;
               } else if (slot == 30) {
                  this.handOver(mod, current.clone());
                  mod.sendMessage(Component.text("Copied " + target.getName() + "'s " + ring.displayName + " to you.", ring.color));
               } else if (slot == 31 || slot == 32) {
                  ItemStack moved = this.shifted(ring, current, slot == 31 ? 1 : -1);
                  if (moved == null) {
                     mod.sendMessage(Component.text(ring.displayName + " can't go any " + (slot == 31 ? "higher" : "lower") + ".", NamedTextColor.RED));
                     return;
                  }

                  target.getInventory().setItem(menu.ringSlot, moved);
                  this.refreshRings(target);
                  TheringssmppluginMod.Ring now = this.ringOf(moved);
                  mod.sendMessage(
                     Component.text(
                        (slot == 31 ? "Upgraded" : "Downgraded") + " to " + now.displayName + " (level " + (this.levelOf(now, moved) + 1) + "/5).", now.color
                     )
                  );
                  target.sendMessage(
                     Component.text("A moderator " + (slot == 31 ? "upgraded" : "downgraded") + " your ring to " + now.displayName + ".", now.color)
                  );
               } else if (slot == 33) {
                  menu.swapping = true;
                  menu.view = TheringssmppluginMod.MenuView.RINGS;
               } else if (slot == 34) {
                  if (!shift) {
                     mod.sendMessage(Component.text("Shift-click to destroy the ring.", NamedTextColor.YELLOW));
                     return;
                  }

                  target.getInventory().setItem(menu.ringSlot, null);
                  this.refreshRings(target);
                  mod.sendMessage(Component.text("Deleted " + target.getName() + "'s " + ring.displayName + ".", NamedTextColor.DARK_RED));
                  target.sendMessage(Component.text("A moderator removed your " + ring.displayName + ".", NamedTextColor.RED));
                  menu.view = TheringssmppluginMod.MenuView.PLAYER;
               }
            }
         }
      }
   }

   private void clickPicker(Player mod, TheringssmppluginMod.ModMenu menu, Player target, int slot, boolean shift) {
      boolean extras = menu.view == TheringssmppluginMod.MenuView.EXTRAS;
      if (slot == 45) {
         boolean wasSwapping = menu.swapping;
         menu.swapping = false;
         if (target == null) {
            menu.view = TheringssmppluginMod.MenuView.PLAYERS;
         } else {
            menu.view = wasSwapping ? TheringssmppluginMod.MenuView.ACTION : TheringssmppluginMod.MenuView.PLAYER;
         }
      } else if (slot == 47 && !extras && !menu.swapping) {
         menu.giveLevel = (menu.giveLevel + 1) % 5;
      } else if (slot == 49) {
         if (menu.target != null && !menu.swapping) {
            menu.target = null;
         }
      } else {
         Player recipient = target == null ? mod : target;
         if (slot == 51 && !menu.swapping) {
            List<TheringssmppluginMod.Ring> all = this.pickerRings(menu);

            for (TheringssmppluginMod.Ring ring : all) {
               this.giveRing(recipient, ring, 1, menu.giveLevel);
            }

            mod.sendMessage(Component.text("Gave " + all.size() + " rings to " + recipient.getName() + ".", NamedTextColor.LIGHT_PURPLE));
         } else {
            List<TheringssmppluginMod.Ring> rings = this.pickerRings(menu);
            int index = slot - 9;
            if (slot >= 9 && index < rings.size()) {
               TheringssmppluginMod.Ring picked = rings.get(index);
               if (!menu.swapping) {
                  int amount = shift ? 5 : 1;
                  this.giveRing(recipient, picked, amount, menu.giveLevel);
                  mod.sendMessage(Component.text("Gave " + amount + " " + picked.displayName + "(s) to " + recipient.getName() + ".", picked.color));
                  if (recipient != mod) {
                     recipient.sendMessage(Component.text("A moderator gave you a " + picked.displayName + ".", picked.color));
                  }
               } else if (target != null) {
                  ItemStack current = target.getInventory().getItem(menu.ringSlot);
                  TheringssmppluginMod.Ring old = this.ringOf(current);
                  if (old == null) {
                     menu.swapping = false;
                     menu.view = TheringssmppluginMod.MenuView.PLAYER;
                  } else {
                     target.getInventory().setItem(menu.ringSlot, this.createRing(picked, this.levelOf(old, current)));
                     this.refreshRings(target);
                     menu.swapping = false;
                     menu.view = TheringssmppluginMod.MenuView.PLAYER;
                     mod.sendMessage(
                        Component.text("Swapped " + target.getName() + "'s " + old.displayName + " for a " + picked.displayName + ".", picked.color)
                     );
                     target.sendMessage(Component.text("A moderator swapped your " + old.displayName + " for a " + picked.displayName + ".", picked.color));
                  }
               }
            }
         }
      }
   }

   private void clickTools(Player mod, TheringssmppluginMod.ModMenu menu, int slot, boolean shift) {
      switch (slot) {
         case 21:
            this.cooldowns.clear();
            mod.sendMessage(Component.text("Cleared every cooldown.", NamedTextColor.AQUA));
            break;
         case 22:
            for (Player p : Bukkit.getOnlinePlayers()) {
               this.refreshRings(p);
            }

            mod.sendMessage(Component.text("Refreshed every player's rings.", NamedTextColor.YELLOW));
            break;
         case 23:
            for (TheringssmppluginMod.Ring ring : normalRings()) {
               this.giveRing(mod, ring, 1, 0);
            }

            mod.sendMessage(Component.text("Gave yourself every ring.", NamedTextColor.LIGHT_PURPLE));
            break;
         case 24:
            for (TheringssmppluginMod.Ring ring : EXTRA_RINGS) {
               this.giveRing(mod, ring, 1, 0);
            }

            mod.sendMessage(Component.text("Gave yourself every extra ring.", NamedTextColor.GOLD));
            break;
         case 25:
            if (!shift) {
               mod.sendMessage(Component.text("Shift-click to reroll everyone's ring.", NamedTextColor.YELLOW));
               return;
            }

            int players = 0;
            int rings = 0;

            for (Player online : Bukkit.getOnlinePlayers()) {
               int n = this.rerollPlayer(online);
               if (n > 0) {
                  players++;
               }

               rings += n;
            }

            mod.sendMessage(Component.text("Rerolled " + rings + " ring(s) for " + players + " player(s).", NamedTextColor.GOLD));
         case 26:
         case 27:
         case 28:
         default:
            break;
         case 29:
            if (!shift) {
               mod.sendMessage(Component.text("Shift-click to remove all your rings.", NamedTextColor.YELLOW));
               return;
            }

            int removed = 0;

            for (int ringSlot : this.ringSlots(mod)) {
               mod.getInventory().setItem(ringSlot, null);
               removed++;
            }

            this.refreshRings(mod);
            mod.sendMessage(Component.text("Removed " + removed + " ring(s).", NamedTextColor.RED));
            break;
         case 30:
            mod.sendMessage(Component.text("Rings online:", NamedTextColor.GOLD));

            for (Player p : this.sortedPlayers()) {
               mod.sendMessage(Component.text(" " + p.getName() + ": ", NamedTextColor.WHITE).append(Component.text(this.ringNames(p), NamedTextColor.GRAY)));
            }
            break;
         case 31:
            mod.setGameMode(mod.getGameMode() == GameMode.CREATIVE ? GameMode.SURVIVAL : GameMode.CREATIVE);
            break;
         case 32:
            int amount = shift ? this.energyMaxStack : 1;
            this.handOver(mod, this.createEnergy(amount));
            mod.sendMessage(Component.text("Gave yourself " + amount + " Energy.", NamedTextColor.AQUA));
            break;
         case 33:
            if (!shift) {
               mod.sendMessage(Component.text("Shift-click to stop every active move.", NamedTextColor.YELLOW));
               return;
            }

            this.cleanupMoves("A moderator stopped every active move");
            mod.sendMessage(Component.text("Stopped every active move.", NamedTextColor.RED));
            break;
         case 34:
            menu.view = TheringssmppluginMod.MenuView.COMMANDS;
            break;
         case 35:
            menu.view = TheringssmppluginMod.MenuView.RECIPES;
      }
   }

   private List<TheringssmppluginMod.FeatureToggle> featureToggles() {
      List<TheringssmppluginMod.FeatureToggle> list = new ArrayList<>();
      list.add(
         new TheringssmppluginMod.FeatureToggle(
            "Rings only work in the offhand",
            Material.AMETHYST_SHARD,
            "On: a ring must be in the offhand to work",
            "Off: a ring works anywhere in the inventory",
            () -> this.offhandOnly,
            v -> this.offhandOnly = v
         )
      );
      list.add(
         new TheringssmppluginMod.FeatureToggle(
            "Soulbound rings",
            chainMaterial(),
            "On: rings are locked to your inventory (no dropping,",
            "chests, frames or bundles) and never drop on death",
            () -> this.soulbound(),
            v -> this.getConfig().set("rings.soulbound", v)
         )
      );
      list.add(
         new TheringssmppluginMod.FeatureToggle(
            "Ring when a player first joins",
            Material.GOLDEN_CARROT,
            "On: new players are given a ring once",
            "(join.ring in config.yml picks which)",
            () -> this.getConfig().getBoolean("join.grant-ring", true),
            v -> this.getConfig().set("join.grant-ring", v)
         )
      );
      list.add(
         new TheringssmppluginMod.FeatureToggle(
            "Energy drops on death",
            Material.ECHO_SHARD,
            "On: every death drops energy",
            "(amount in config.yml: ringsettings.energy.drop-amount)",
            () -> this.energyDropOnDeath,
            v -> this.energyDropOnDeath = v
         )
      );
      list.add(
         new TheringssmppluginMod.FeatureToggle(
            "Tsunami surfing",
            Material.OAK_BOAT,
            "On: Tide Ring owners can surf with /tsunamisurftoggle",
            "Off: nobody surfs",
            () -> this.getConfig().getBoolean("features.surfing", true),
            v -> this.getConfig().set("features.surfing", v)
         )
      );
      return list;
   }

   private static Sound chainSound(String action) {
      for (String key : new String[]{"block.iron_chain." + action, "block.chain." + action}) {
         Sound sound = (Sound)Registry.SOUNDS.get(NamespacedKey.minecraft(key));
         if (sound != null) {
            return sound;
         }
      }

      return Sound.BLOCK_ANVIL_PLACE;
   }

   private static Material chainMaterial() {
      Material chain = Material.matchMaterial("IRON_CHAIN");
      if (chain == null) {
         chain = Material.matchMaterial("CHAIN");
      }

      return chain != null ? chain : Material.IRON_BARS;
   }

   private void renderToggles(Inventory inv) {
      List<TheringssmppluginMod.FeatureToggle> toggles = this.featureToggles();

      for (int i = 0; i < toggles.size() && i < 9; i++) {
         TheringssmppluginMod.FeatureToggle t = toggles.get(i);
         boolean on = t.get().getAsBoolean();
         inv.setItem(
            9 + i,
            this.icon(
               t.icon(), t.label() + ": " + onOff(on), on ? NamedTextColor.GREEN : NamedTextColor.RED, on, t.line1(), t.line2(), "Click to turn " + onOff(!on)
            )
         );
      }

      for (int i = 0; i < this.pluginCommands.size() && i < 27; i++) {
         TheringssmppluginMod.FnCommand command = this.pluginCommands.get(i);
         boolean on = !DISABLED_COMMANDS.contains(command.getName());
         boolean locked = PROTECTED_COMMANDS.contains(command.getName());
         inv.setItem(
            18 + i,
            this.icon(
               on ? Material.LIME_DYE : Material.RED_DYE,
               "/" + command.getName() + ": " + onOff(on),
               on ? NamedTextColor.GREEN : NamedTextColor.RED,
               false,
               command.getDescription(),
               "Who can use it: " + command.needsText(),
               locked ? "(always on)" : "Click to turn " + onOff(!on),
               on ? "" : "Off: only admins can still use it"
            )
         );
      }

      inv.setItem(45, this.icon(Material.ARROW, "Back to tools", NamedTextColor.YELLOW, false));
   }

   private void clickToggles(Player mod, TheringssmppluginMod.ModMenu menu, int slot) {
      if (slot == 45) {
         menu.view = TheringssmppluginMod.MenuView.TOOLS;
      } else {
         List<TheringssmppluginMod.FeatureToggle> toggles = this.featureToggles();
         if (slot >= 9 && slot < 9 + toggles.size() && slot < 18) {
            TheringssmppluginMod.FeatureToggle t = toggles.get(slot - 9);
            t.set().accept(!t.get().getAsBoolean());
            this.saveRingSettings();

            for (Player online : Bukkit.getOnlinePlayers()) {
               this.refreshRings(online);
            }
         } else {
            int index = slot - 18;
            if (index >= 0 && index < this.pluginCommands.size() && index < 27) {
               TheringssmppluginMod.FnCommand command = this.pluginCommands.get(index);
               if (PROTECTED_COMMANDS.contains(command.getName())) {
                  mod.sendMessage(Component.text("This command always stays on.", NamedTextColor.YELLOW));
               } else {
                  if (!DISABLED_COMMANDS.remove(command.getName())) {
                     DISABLED_COMMANDS.add(command.getName());
                  }

                  this.saveRingSettings();

                  for (Player online : Bukkit.getOnlinePlayers()) {
                     online.updateCommands();
                  }
               }
            }
         }
      }
   }

   private ItemStack recipeResult(TheringssmppluginMod.RecipeDef def) {
      ItemStack result = def.id.equals("energy") ? this.createEnergy(def.amount) : this.createReroller();
      result.setAmount(Math.max(1, Math.min(result.getMaxStackSize(), def.amount)));
      return result;
   }

   private ItemStack tokenItem(String token) {
      if (token == null || token.isEmpty()) {
         return null;
      } else if (token.equals("ENERGY")) {
         return this.createEnergy(1);
      } else {
         Material material = Material.matchMaterial(token);
         return material != null && !material.isAir() && material.isItem() ? new ItemStack(material) : null;
      }
   }

   private void registerRecipes() {
      for (TheringssmppluginMod.RecipeDef def : this.recipes.values()) {
         try {
            this.registerRecipe(def);
         } catch (RuntimeException var4) {
            this.getLogger().warning("Could not register the " + def.title + " recipe: " + var4);
         }
      }
   }

   private void registerRecipe(TheringssmppluginMod.RecipeDef def) {
      NamespacedKey key = new NamespacedKey(this, "recipe_" + def.id);
      Bukkit.removeRecipe(key);
      if (def.enabled) {
         int minRow = 3;
         int maxRow = -1;
         int minCol = 3;
         int maxCol = -1;

         for (int i = 0; i < 9; i++) {
            if (def.grid[i] != null && !def.grid[i].isEmpty()) {
               minRow = Math.min(minRow, i / 3);
               maxRow = Math.max(maxRow, i / 3);
               minCol = Math.min(minCol, i % 3);
               maxCol = Math.max(maxCol, i % 3);
            }
         }

         if (maxRow >= 0) {
            ShapedRecipe recipe = new ShapedRecipe(key, this.recipeResult(def));
            String[] rows = new String[maxRow - minRow + 1];
            Map<String, Character> letters = new LinkedHashMap<>();

            for (int r = minRow; r <= maxRow; r++) {
               StringBuilder row = new StringBuilder();

               for (int c = minCol; c <= maxCol; c++) {
                  String token = def.grid[r * 3 + c];
                  if (token != null && !token.isEmpty()) {
                     Character letter = letters.get(token);
                     if (letter == null) {
                        letter = (char)(65 + letters.size());
                        letters.put(token, letter);
                     }

                     row.append(letter);
                  } else {
                     row.append(' ');
                  }
               }

               rows[r - minRow] = row.toString();
            }

            recipe.shape(rows);

            for (Entry<String, Character> entry : letters.entrySet()) {
               ItemStack item = this.tokenItem(entry.getKey());
               if (item == null) {
                  this.getLogger().warning("Recipe " + def.id + ": unknown ingredient " + entry.getKey() + ", recipe not registered.");
                  return;
               }

               recipe.setIngredient(
                  entry.getValue(), (RecipeChoice)(entry.getKey().equals("ENERGY") ? new ExactChoice(item) : new MaterialChoice(item.getType()))
               );
            }

            Bukkit.addRecipe(recipe);
         }
      }
   }

   private void renderRecipes(Inventory inv) {
      int slot = 9;

      for (TheringssmppluginMod.RecipeDef def : this.recipes.values()) {
         ItemStack shown = def.id.equals("energy") ? this.createEnergy(1) : this.createReroller();
         ItemMeta meta = shown.getItemMeta();
         meta.displayName(
            Component.text(def.title + " recipe: " + onOff(def.enabled), def.enabled ? NamedTextColor.GREEN : NamedTextColor.RED)
               .decoration(TextDecoration.ITALIC, false)
         );
         meta.lore(List.of(this.plain("Makes " + def.amount, NamedTextColor.GRAY), this.plain("Click to edit the recipe", NamedTextColor.YELLOW)));
         shown.setItemMeta(meta);
         inv.setItem(slot++, shown);
      }

      inv.setItem(45, this.icon(Material.ARROW, "Back to tools", NamedTextColor.YELLOW, false));
   }

   private void clickRecipes(Player mod, TheringssmppluginMod.ModMenu menu, int slot) {
      if (slot == 45) {
         menu.view = TheringssmppluginMod.MenuView.TOOLS;
      } else {
         int index = slot - 9;
         if (index >= 0 && index < this.recipes.size()) {
            this.openRecipeEditor(mod, new ArrayList<>(this.recipes.values()).get(index));
         }
      }
   }

   private void openRecipeEditor(Player mod, TheringssmppluginMod.RecipeDef def) {
      TheringssmppluginMod.RecipeEditor editor = new TheringssmppluginMod.RecipeEditor();
      editor.def = def;
      editor.enabled = def.enabled;
      editor.amount = def.amount;
      editor.inventory = Bukkit.createInventory(editor, 36, Component.text("Recipe: " + def.title, NamedTextColor.DARK_GREEN));

      for (int i = 0; i < 9; i++) {
         editor.inventory.setItem(RECIPE_GRID[i], this.tokenItem(def.grid[i]));
      }

      this.renderRecipeEditor(editor);
      mod.openInventory(editor.inventory);
   }

   private void renderRecipeEditor(TheringssmppluginMod.RecipeEditor editor) {
      Inventory inv = editor.inventory;
      inv.setItem(14, this.recipeResult(editor.def));
      inv.setItem(15, this.icon(Material.PAPER, "Makes: " + editor.amount, NamedTextColor.WHITE, false, "Left-click +1, right-click -1", "Shift: 8 at a time"));
      inv.setItem(
         16,
         this.icon(
            editor.enabled ? Material.LIME_DYE : Material.RED_DYE,
            "Recipe: " + onOff(editor.enabled),
            editor.enabled ? NamedTextColor.GREEN : NamedTextColor.RED,
            false,
            "Click to turn it " + onOff(!editor.enabled)
         )
      );
      inv.setItem(
         5,
         this.icon(
            Material.BOOK,
            "How to edit",
            NamedTextColor.AQUA,
            false,
            "Pick up an item with your cursor, then click a grid slot",
            "to put it there. Click a slot with an empty cursor to clear it.",
            "Nothing is taken from you. Put the Energy item in the grid",
            "to require real Energy. Press Save when you are done."
         )
      );
      inv.setItem(23, this.icon(Material.EMERALD, "Save and apply", NamedTextColor.GREEN, false, "Registers the recipe right away"));
      inv.setItem(25, this.icon(Material.BARRIER, "Close without saving", NamedTextColor.RED, false));
   }

   @EventHandler
   public void onRecipeEditorClick(InventoryClickEvent event) {
      if (event.getInventory().getHolder() instanceof TheringssmppluginMod.RecipeEditor editor && event.getWhoClicked() instanceof Player mod) {
         if (!this.canMod(mod)) {
            event.setCancelled(true);
            mod.closeInventory();
         } else if (event.getClickedInventory() != event.getInventory()) {
            if (event.isShiftClick() || event.getClick() == ClickType.DOUBLE_CLICK) {
               event.setCancelled(true);
            }
         } else {
            event.setCancelled(true);
            int slot = event.getSlot();

            for (int gridSlot : RECIPE_GRID) {
               if (gridSlot == slot) {
                  ItemStack cursor = event.getCursor();
                  if (cursor != null && !cursor.getType().isAir()) {
                     ItemStack ghost = cursor.clone();
                     ghost.setAmount(1);
                     editor.inventory.setItem(slot, ghost);
                  } else {
                     editor.inventory.setItem(slot, null);
                  }

                  return;
               }
            }

            switch (slot) {
               case 15:
                  editor.amount = Math.max(1, Math.min(64, editor.amount + (event.isRightClick() ? -1 : 1) * (event.isShiftClick() ? 8 : 1)));
                  break;
               case 16:
                  editor.enabled = !editor.enabled;
                  break;
               case 23:
                  String[] tokens = new String[9];
                  boolean any = false;

                  for (int i = 0; i < 9; i++) {
                     ItemStack item = editor.inventory.getItem(RECIPE_GRID[i]);
                     tokens[i] = item != null && !item.getType().isAir() ? (this.isEnergy(item) ? "ENERGY" : item.getType().name()) : "";
                     any |= !tokens[i].isEmpty();
                  }

                  if (!any) {
                     mod.sendMessage(Component.text("Put at least one ingredient in the grid.", NamedTextColor.RED));
                     return;
                  }

                  editor.def.grid = tokens;
                  editor.def.amount = editor.amount;
                  editor.def.enabled = editor.enabled;
                  this.saveRingSettings();
                  this.registerRecipe(editor.def);
                  mod.sendMessage(Component.text("Saved the " + editor.def.title + " recipe (" + onOff(editor.def.enabled) + ").", NamedTextColor.GREEN));
                  break;
               case 25:
                  this.later(mod::closeInventory, 1L);
                  return;
               default:
                  return;
            }

            this.renderRecipeEditor(editor);
         }
      }
   }

   @EventHandler
   public void onRecipeEditorDrag(InventoryDragEvent event) {
      if (event.getInventory().getHolder() instanceof TheringssmppluginMod.RecipeEditor) {
         event.setCancelled(true);
      }
   }

   private int particleN(int count) {
      if (count > this.particleCap) {
         count = this.particleCap;
      }

      double m = this.particleIntensity;
      if (m >= 0.999) {
         return count;
      } else if (m <= 0.0) {
         return -1;
      } else if (count <= 0) {
         return RANDOM.nextDouble() < m ? count : -1;
      } else {
         double v = count * m;
         int n = (int)v;
         if (RANDOM.nextDouble() < v - n) {
            n++;
         }

         return n <= 0 ? -1 : n;
      }
   }

   private int fxCount(int count) {
      int n = this.particleN(count);
      return n < 0 ? 0 : n;
   }

   private void emitParticle(World w, Particle p, Location l, int count) {
      int n = this.particleN(count);
      if (n >= 0) {
         w.spawnParticle(p, l, n);
      }
   }

   void emitParticle(World w, Particle p, Location l, int count, double ox, double oy, double oz, double extra) {
      int n = this.particleN(count);
      if (n >= 0) {
         w.spawnParticle(p, l, n, ox, oy, oz, extra);
      }
   }

   <T> void emitParticle(World w, Particle p, Location l, int count, double ox, double oy, double oz, double extra, T data) {
      int n = this.particleN(count);
      if (n >= 0) {
         w.spawnParticle(p, l, n, ox, oy, oz, extra, data);
      }
   }

   private void emitParticle(World w, Particle p, double x, double y, double z, int count, double ox, double oy, double oz, double extra) {
      int n = this.particleN(count);
      if (n >= 0) {
         w.spawnParticle(p, x, y, z, n, ox, oy, oz, extra);
      }
   }

   void emitParticle(Player pl, Particle p, Location l, int count, double ox, double oy, double oz, double extra) {
      int n = this.particleN(count);
      if (n >= 0) {
         pl.spawnParticle(p, l, n, ox, oy, oz, extra);
      }
   }

   <T> void emitParticle(Player pl, Particle p, Location l, int count, double ox, double oy, double oz, double extra, T data) {
      int n = this.particleN(count);
      if (n >= 0) {
         pl.spawnParticle(p, l, n, ox, oy, oz, extra, data);
      }
   }

   private void fxCleanup() {
      for (Entity e : new ArrayList<>(this.fxEntities)) {
         if (e.isValid()) {
            e.remove();
         }
      }

      this.fxEntities.clear();
   }

   private void fxKill(Entity e) {
      if (e != null) {
         this.fxEntities.remove(e);
         if (e.isValid()) {
            e.remove();
         }
      }
   }

   private void fxRun(final int period, final int duration, final IntPredicate body) {
      (new BukkitRunnable() {
         int t = 0;

         public void run() {
            boolean go;
            try {
               go = this.t <= duration && body.test(this.t);
            } catch (RuntimeException var3) {
               go = false;
            }

            if (!go) {
               this.cancel();
            } else {
               this.t = this.t + period;
            }
         }
      }).runTaskTimer(this, 0L, period);
   }

   private Vector fxRight(Player p) {
      Vector f = p.getEyeLocation().getDirection().setY(0);
      if (f.lengthSquared() < 1.0E-4) {
         f = new Vector(0, 0, 1);
      }

      f.normalize();
      return new Vector(-f.getZ(), 0.0, f.getX());
   }

   private void fxDust(Location at, Color color, float size) {
      this.emitParticle(at.getWorld(), Particle.DUST, at, 1, 0.0, 0.0, 0.0, 0.0, new DustOptions(color, size));
   }

   private void fxDust(Location at, Color from, Color to, float size) {
      this.emitParticle(at.getWorld(), Particle.DUST_COLOR_TRANSITION, at, 1, 0.0, 0.0, 0.0, 0.0, new DustTransition(from, to, size));
   }

   private Transformation fxCentered(Quaternionf rot, float sx, float sy, float sz) {
      Vector3f t = new Vector3f(sx / 2.0F, sy / 2.0F, sz / 2.0F).rotate(rot).negate();
      return new Transformation(t, new Quaternionf(rot), new Vector3f(sx, sy, sz), new Quaternionf());
   }

   private BlockDisplay fxBlock(Location at, BlockData data, float size, boolean glow) {
      BlockDisplay d = (BlockDisplay)at.getWorld().spawn(at, BlockDisplay.class, e -> {
         e.setBlock(data);
         e.setPersistent(false);
         e.setTeleportDuration(1);
         if (glow) {
            e.setBrightness(new Brightness(15, 15));
         }

         e.setTransformation(this.fxCentered(new Quaternionf(), size, size, size));
      });
      this.fxEntities.add(d);
      return d;
   }

   private ItemDisplay fxItem(Location at, ItemStack stack, float size, boolean faceCamera) {
      ItemDisplay d = (ItemDisplay)at.getWorld().spawn(at, ItemDisplay.class, e -> {
         e.setItemStack(stack);
         e.setItemDisplayTransform(ItemDisplayTransform.FIXED);
         e.setBillboard(faceCamera ? Billboard.CENTER : Billboard.FIXED);
         e.setBrightness(new Brightness(15, 15));
         e.setPersistent(false);
         e.setTeleportDuration(1);
         e.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(size, size, size), new Quaternionf()));
      });
      this.fxEntities.add(d);
      return d;
   }

   private BlockData fxGround(Location at) {
      Block b = at.getBlock();

      for (int i = 0; i < 6; i++) {
         Material m = b.getType();
         if (m.isSolid() && m.isOccluding() && m != Material.BEDROCK && !(b.getState() instanceof TileState)) {
            return b.getBlockData();
         }

         b = b.getRelative(BlockFace.DOWN);
      }

      return Material.STONE.createBlockData();
   }

   private Block fxTopBlock(World w, int x, int y, int z) {
      for (int dy = 2; dy >= -3; dy--) {
         Block b = w.getBlockAt(x, y + dy, z);
         Material m = b.getType();
         if (m.isSolid()
            && m.isOccluding()
            && m != Material.BEDROCK
            && b.getRelative(BlockFace.UP).isPassable()
            && !b.getRelative(BlockFace.UP).isLiquid()
            && !(b.getState() instanceof TileState)) {
            return b;
         }
      }

      return null;
   }

   private void fxDebris(Location origin, BlockData[] data, int wanted, double power, final boolean fiery) {
      final World w = origin.getWorld();
      int count = this.fxCount(wanted);
      if (count > 0) {
         final List<TheringssmppluginMod.FxPiece> pieces = new ArrayList<>();

         for (int i = 0; i < count; i++) {
            TheringssmppluginMod.FxPiece pc = new TheringssmppluginMod.FxPiece();
            BlockData bd = data[RANDOM.nextInt(data.length)];
            pc.size = 0.18F + RANDOM.nextFloat() * 0.34F;
            pc.p = origin.clone().add((RANDOM.nextDouble() - 0.5) * 0.6, 0.25, (RANDOM.nextDouble() - 0.5) * 0.6);
            double a = RANDOM.nextDouble() * Math.PI * 2.0;
            double h = power * (0.25 + RANDOM.nextDouble() * 0.6);
            pc.v = new Vector(Math.cos(a) * h, power * (0.45 + RANDOM.nextDouble() * 0.55), Math.sin(a) * h);
            pc.axis = new Vector3f(RANDOM.nextFloat() - 0.5F + 0.01F, RANDOM.nextFloat() - 0.5F, RANDOM.nextFloat() - 0.5F).normalize();
            pc.spin = 0.2F + RANDOM.nextFloat() * 0.4F;
            pc.d = this.fxBlock(pc.p, bd, pc.size, fiery);
            pieces.add(pc);
         }

         final BlockData puff = data[0];
         (new BukkitRunnable() {
               int t = 0;

               public void run() {
                  boolean any = false;

                  for (TheringssmppluginMod.FxPiece pc : pieces) {
                     if (pc.d != null && pc.d.isValid()) {
                        pc.v.setY(pc.v.getY() - 0.08);
                        Location next = pc.p.clone().add(pc.v);
                        if (pc.v.getY() < 0.0 && !next.getBlock().isPassable()) {
                           TheringssmppluginMod.this.emitParticle(w, Particle.BLOCK, pc.p, 6, 0.15, 0.05, 0.15, 0.0, puff);
                           if (fiery) {
                              TheringssmppluginMod.this.emitParticle(w, Particle.LAVA, pc.p, 2, 0.1, 0.05, 0.1, 0.0);
                           }

                           TheringssmppluginMod.this.fxKill(pc.d);
                           pc.d = null;
                        } else {
                           pc.p = next;
                           pc.angle = pc.angle + pc.spin;
                           pc.d.teleport(pc.p);
                           pc.d
                              .setTransformation(
                                 TheringssmppluginMod.this.fxCentered(
                                    new Quaternionf().rotationAxis(pc.angle, pc.axis.x, pc.axis.y, pc.axis.z), pc.size, pc.size, pc.size
                                 )
                              );
                           if (fiery && this.t % 2 == 0) {
                              TheringssmppluginMod.this.emitParticle(w, Particle.FLAME, pc.p, 1, 0.03, 0.03, 0.03, 0.01);
                           }

                           any = true;
                        }
                     }
                  }

                  if (!any || ++this.t > 70) {
                     for (TheringssmppluginMod.FxPiece pcx : pieces) {
                        TheringssmppluginMod.this.fxKill(pcx.d);
                     }

                     this.cancel();
                  }
               }
            })
            .runTaskTimer(this, 0L, 1L);
      }
   }

   private void fxDebris(Location origin, int count, double power) {
      this.fxDebris(origin, new BlockData[]{this.fxGround(origin.clone().subtract(0.0, 1.0, 0.0))}, count, power, false);
   }

   private void fxPop(Block top, float rise) {
      World w = top.getWorld();
      Location base = top.getLocation();
      BlockData data = top.getBlockData();
      Block above = top.getRelative(BlockFace.UP);
      int blockLight = Math.max(0, Math.min(15, above.getLightFromBlocks()));
      int skyLight = Math.max(0, Math.min(15, above.getLightFromSky()));
      BlockDisplay d = (BlockDisplay)w.spawn(base.clone().add(0.0, 0.02, 0.0), BlockDisplay.class, e -> {
         e.setBlock(data);
         e.setPersistent(false);
         e.setTeleportDuration(1);
         e.setBrightness(new Brightness(blockLight, skyLight));
         e.setTransformation(new Transformation(new Vector3f(0.02F, 0.0F, 0.02F), new Quaternionf(), new Vector3f(0.96F, 0.96F, 0.96F), new Quaternionf()));
      });
      this.fxEntities.add(d);
      this.emitParticle(w, Particle.BLOCK, base.clone().add(0.5, 1.0, 0.5), 4, 0.3, 0.1, 0.3, 0.0, data);
      int life = 9;
      this.fxRun(1, 9, t -> {
         if (!d.isValid()) {
            return false;
         } else if (t >= 9) {
            this.fxKill(d);
            return false;
         } else {
            d.teleport(base.clone().add(0.0, 0.02 + Math.sin(Math.PI * t / 9.0) * rise, 0.0));
            return true;
         }
      });
   }

   private void fxGroundWave(Location center, double radius, double height) {
      World w = center.getWorld();
      int maxR = (int)Math.ceil(radius);
      this.fxRun(
         1,
         maxR + 2,
         t -> {
            int r = t + 1;
            if (r > maxR) {
               return false;
            } else {
               int pts = this.fxCount(Math.max(6, (int)(r * 2.0)));

               for (int i = 0; i < pts; i++) {
                  double a = i * Math.PI * 2.0 / Math.max(1, pts) + RANDOM.nextDouble() * 0.2;
                  Block top = this.fxTopBlock(
                     w, (int)Math.floor(center.getX() + Math.cos(a) * r), center.getBlockY(), (int)Math.floor(center.getZ() + Math.sin(a) * r)
                  );
                  if (top != null) {
                     this.fxPop(top, (float)Math.max(0.15, height * (1.0 - r / (maxR + 1.5))));
                  }
               }

               return true;
            }
         }
      );
   }

   private void fxHelix(Location base, double height, double radius, int ticks, Color a, Color b, int strands) {
      World w = base.getWorld();
      this.fxRun(1, ticks, t -> {
         double top = height * Math.min(1.0, (t + 1.0) / ticks);

         for (int s = 0; s < strands; s++) {
            for (int k = 0; k < 4; k++) {
               double h = Math.max(0.0, top - k * 0.18);
               double ang = h * 3.0 + t * 0.45 + s * Math.PI * 2.0 / strands;
               this.fxDust(base.clone().add(Math.cos(ang) * radius, h, Math.sin(ang) * radius), a, b, 1.3F - k * 0.2F);
            }
         }

         return true;
      });
   }

   private void fxStreak(Location from, Location to, Color a, Color b) {
      Vector step = to.toVector().subtract(from.toVector());
      double len = step.length();
      if (!(len < 0.2)) {
         step.normalize();

         for (double d = 0.0; d < len; d += 0.4) {
            this.fxDust(from.clone().add(step.clone().multiply(d)).add(0.0, Math.sin(d * 2.2) * 0.12, 0.0), (int)(d / 0.4) % 2 == 0 ? a : b, 1.1F);
         }
      }
   }

   private void fxSigil(Location center, double radius, int ticks, Color color, boolean hexagram) {
      World w = center.getWorld();
      this.fxRun(2, ticks, t -> {
         double spin = t * 0.05;

         for (int i = 0; i < 40; i++) {
            double a = i * Math.PI * 2.0 / 40.0;
            this.fxDust(center.clone().add(Math.cos(a) * radius, 0.12, Math.sin(a) * radius), color, 1.2F);
         }

         int tri = hexagram ? 2 : 0;

         for (int s = 0; s < tri; s++) {
            for (int e = 0; e < 3; e++) {
               double a1 = spin + s * Math.PI / 3.0 + e * Math.PI * 2.0 / 3.0;
               double a2 = a1 + (Math.PI * 2.0 / 3.0);
               Location p1 = center.clone().add(Math.cos(a1) * radius, 0.12, Math.sin(a1) * radius);
               Location p2 = center.clone().add(Math.cos(a2) * radius, 0.12, Math.sin(a2) * radius);

               for (int k = 0; k < 8; k++) {
                  this.fxDust(p1.clone().add(p2.clone().subtract(p1).toVector().multiply(k / 8.0)), color, 1.0F);
               }
            }
         }

         return true;
      });
   }

   private void fxAbilityFlourish(Player p, TheringssmppluginMod.Ability a) {
      try {
         RingFx.cast(this, p, a);
         switch (a) {
            case TIME_STASIS:
               this.fxTimeWarp(p);
               break;
            case THE_WORLD:
               this.fxTheWorld(p);
               break;
            case NATURES_TOUCH:
               this.fxNaturesTouch(p);
               break;
            case WILT:
               this.fxWilt(p);
               break;
            case RING_OF_LIFE:
               this.fxRingOfLife(p);
               break;
            case WHIRLPOOL:
               this.fxWhirlpool(p);
               break;
            case BUBBLE_SHIELD:
               this.fxBubble(p);
            case TSUNAMI:
            case FIRE_SHOT:
            case METEOR_FALL:
            case TORNADO:
            case HAUNT:
            case SPIRIT_REALM:
            default:
               break;
            case MINI_VOLCANO:
               this.fxMiniVolcano(p);
               break;
            case GUST:
               this.fxGust(p);
               break;
            case WIND_DASH:
               this.fxWindDash(p);
               break;
            case CURSE:
               this.fxCurse(p);
               break;
            case HEAVY_LIFT:
               this.fxHeavyLift(p);
               break;
            case PROTEIN_SHAKE:
               this.fxProteinShake(p);
               break;
            case BONE_CRUSHER:
               this.fxBoneCrusher(p);
               break;
            case QUICK_HANDS:
               this.fxQuickHands(p);
         }
      } catch (RuntimeException var4) {
         this.getLogger().warning("Flourish for " + a + " failed: " + var4);
      }
   }

   private void fxQuickHands(Player p) {
      World w = p.getWorld();
      w.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.35F, 2.0F);
      this.fxHelix(p.getLocation(), 2.2, 0.7, 12, Color.fromRGB(90, 255, 255), Color.WHITE, 2);
      this.fxRun(2, 40, t -> {
         if (!p.isOnline()) {
            return false;
         } else {
            Location c = p.getLocation().add(0.0, 1.0, 0.0);

            for (int side = -1; side <= 1; side += 2) {
               Location hand = c.clone().add(this.fxRight(p).multiply(0.45 * side)).add(0.0, -0.1, 0.0);
               Location tip = hand.clone().add((RANDOM.nextDouble() - 0.5) * 0.9, (RANDOM.nextDouble() - 0.5) * 0.9, (RANDOM.nextDouble() - 0.5) * 0.9);
               this.fxStreak(hand, tip, Color.fromRGB(120, 255, 255), Color.WHITE);
               this.emitParticle(w, Particle.ELECTRIC_SPARK, hand, 3, 0.15, 0.15, 0.15, 0.05);
            }

            return true;
         }
      });
   }

   private void fxTimeWarp(Player p) {
      World w = p.getWorld();
      List<ItemDisplay> clocks = new ArrayList<>();

      for (int i = 0; i < 4; i++) {
         clocks.add(this.fxItem(p.getLocation().add(0.0, 1.2, 0.0), new ItemStack(Material.CLOCK), 0.55F, true));
      }

      w.playSound(p.getLocation(), Sound.BLOCK_BELL_RESONATE, 1.0F, 0.6F);
      this.fxRun(1, 80, t -> {
         if (p.isOnline() && !p.isDead()) {
            Location c = p.getLocation();
            if (t % 2 == 0) {
               for (int ixx = 0; ixx < 36; ixx++) {
                  double a = ixx * Math.PI * 2.0 / 36.0;
                  this.fxDust(c.clone().add(Math.cos(a) * 2.6, 0.12, Math.sin(a) * 2.6), Color.fromRGB(190, 120, 255), 1.2F);
               }

               for (int h = 0; h < 12; h++) {
                  double a = h * Math.PI / 6.0;

                  for (double r = 2.1; r <= 2.6; r += 0.25) {
                     this.fxDust(c.clone().add(Math.cos(a) * r, 0.12, Math.sin(a) * r), Color.WHITE, 1.0F);
                  }
               }

               double minute = t * 0.32;
               double hour = t * 0.027;

               for (double r = 0.3; r <= 2.3; r += 0.25) {
                  this.fxDust(c.clone().add(Math.cos(minute) * r, 0.14, Math.sin(minute) * r), Color.fromRGB(255, 235, 160), 1.1F);
               }

               for (double r = 0.3; r <= 1.5; r += 0.25) {
                  this.fxDust(c.clone().add(Math.cos(hour) * r, 0.14, Math.sin(hour) * r), Color.fromRGB(255, 200, 90), 1.4F);
               }
            }

            for (int ix = 0; ix < clocks.size(); ix++) {
               double a = t * 0.12 + ix * Math.PI / 2.0;
               clocks.get(ix).teleport(c.clone().add(Math.cos(a) * 1.6, 1.2 + Math.sin(t * 0.15 + ix) * 0.25, Math.sin(a) * 1.6));
            }

            if (t % 4 == 0) {
               this.emitParticle(w, Particle.REVERSE_PORTAL, c.clone().add(0.0, 1.0, 0.0), 6, 0.4, 0.8, 0.4, 0.15);
            }

            if (t >= 76) {
               for (ItemDisplay d : clocks) {
                  this.fxKill(d);
               }
            }

            return true;
         } else {
            for (ItemDisplay d : clocks) {
               this.fxKill(d);
            }

            return false;
         }
      });
   }

   private void fxProteinShake(Player p) {
      World w = p.getWorld();
      ItemDisplay bottle = this.fxItem(
         p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(0.7)).add(0.0, -0.3, 0.0), new ItemStack(Material.HONEY_BOTTLE), 0.6F, true
      );
      this.fxRun(
         1,
         16,
         t -> {
            if (!p.isOnline()) {
               this.fxKill(bottle);
               return false;
            } else {
               Location eye = p.getEyeLocation();
               bottle.teleport(eye.clone().add(eye.getDirection().multiply(0.55 - t * 0.02)).add(0.0, -0.3 + t * 0.03, 0.0));
               bottle.setTransformation(
                  new Transformation(new Vector3f(), new Quaternionf().rotateZ(-t * 0.07F), new Vector3f(0.6F, 0.6F, 0.6F), new Quaternionf())
               );
               if (t >= 14) {
                  this.fxKill(bottle);
                  Location feet = p.getLocation();
                  w.playSound(feet, Sound.ENTITY_IRON_GOLEM_REPAIR, 1.0F, 0.6F);
                  w.playSound(feet, Sound.ENTITY_RAVAGER_ROAR, 0.6F, 1.4F);
                  this.fxGroundWave(feet, 4.5, 0.55);
                  this.fxDebris(feet, 10, 0.55);
                  this.fxHelix(feet, 2.6, 0.9, 14, Color.fromRGB(255, 70, 60), Color.fromRGB(255, 200, 70), 3);
                  this.emitParticle(w, Particle.CRIT, feet.clone().add(0.0, 1.0, 0.0), 30, 0.5, 0.8, 0.5, 0.4);
                  return false;
               } else {
                  return true;
               }
            }
         }
      );
   }

   private void fxBoneCrusher(Player p) {
      World w = p.getWorld();
      List<ItemDisplay> bones = new ArrayList<>();

      for (int i = 0; i < 8; i++) {
         bones.add(this.fxItem(p.getLocation().add(0.0, 1.0, 0.0), new ItemStack(Material.BONE), 0.8F, false));
      }

      this.fxGroundWave(p.getLocation(), 5.0, 0.6);
      this.fxDebris(p.getLocation(), 12, 0.6);

      for (int s = 0; s < 8; s++) {
         double base = s * Math.PI / 4.0 + RANDOM.nextDouble() * 0.3;
         Location c = p.getLocation().add(0.0, 0.1, 0.0);
         this.fxRun(
            1,
            8,
            t -> {
               double r = 0.5 + t * 0.55;
               this.fxDust(
                  c.clone().add(Math.cos(base + Math.sin(r * 2.0) * 0.12) * r, 0.0, Math.sin(base + Math.sin(r * 2.0) * 0.12) * r),
                  Color.fromRGB(30, 25, 25),
                  1.5F
               );
               return true;
            }
         );
      }

      this.fxRun(
         1,
         70,
         t -> {
            if (p.isOnline() && !p.isDead() && t < 66) {
               double out = Math.min(2.6, 0.4 + t * 0.28);

               for (int i = 0; i < bones.size(); i++) {
                  double a = t * 0.16 + i * Math.PI / 4.0;
                  Location at = p.getLocation().add(Math.cos(a) * out, 1.0 + Math.sin(t * 0.2 + i) * 0.35, Math.sin(a) * out);
                  ItemDisplay d = bones.get(i);
                  d.teleport(at);
                  d.setTransformation(
                     new Transformation(
                        new Vector3f(), new Quaternionf().rotateY((float)(-a)).rotateZ(t * 0.25F), new Vector3f(0.8F, 0.8F, 0.8F), new Quaternionf()
                     )
                  );
               }

               return true;
            } else {
               for (ItemDisplay d : bones) {
                  if (d.isValid()) {
                     this.emitParticle(w, Particle.ITEM, d.getLocation(), 6, 0.2, 0.2, 0.2, 0.05, new ItemStack(Material.BONE_MEAL));
                  }

                  this.fxKill(d);
               }

               return false;
            }
         }
      );
   }

   private void fxHeavyLift(Player p) {
      long now = System.currentTimeMillis();

      for (Entry<UUID, Long> entry : new ArrayList<>(this.liftedUntil.entrySet())) {
         if (entry.getValue() >= now + 2000L
            && Bukkit.getEntity(entry.getKey()) instanceof LivingEntity victim
            && !(victim.getLocation().distanceSquared(p.getLocation()) > 400.0)) {
            World w = victim.getWorld();
            Location feet = victim.getLocation();
            RayTraceResult down = w.rayTraceBlocks(feet.clone().add(0.0, 0.1, 0.0), new Vector(0, -1, 0), 8.0, FluidCollisionMode.NEVER, true);
            double groundY = down != null && down.getHitPosition() != null ? down.getHitPosition().getY() : feet.getY() - 4.0;
            int blocks = Math.max(1, (int)Math.round(feet.getY() - groundY));
            List<BlockDisplay> column = new ArrayList<>();
            List<BlockData> datas = new ArrayList<>();

            for (int i = 0; i < blocks; i++) {
               Location layer = new Location(w, feet.getX(), groundY - 0.5 + i + 0.45, feet.getZ());
               BlockData bd = i == blocks - 1
                  ? this.fxGround(feet.clone().subtract(0.0, 1.2, 0.0))
                  : (i % 2 == 0 ? Material.DIRT.createBlockData() : this.fxGround(feet.clone().subtract(0.0, 3.0, 0.0)));
               datas.add(bd);
               BlockDisplay d = this.fxBlock(layer.clone().add(0.0, -1.0, 0.0), bd, 0.8F, false);
               column.add(d);
               Bukkit.getScheduler().runTaskLater(this, () -> {
                  if (d.isValid()) {
                     d.teleport(layer);
                  }
               }, 2L + i * 2L);
            }

            w.playSound(feet, Sound.BLOCK_GRAVEL_BREAK, 1.5F, 0.5F);
            this.fxGroundWave(new Location(w, feet.getX(), groundY, feet.getZ()), 4.0, 0.5);
            this.fxDebris(new Location(w, feet.getX(), groundY + 0.3, feet.getZ()), 8, 0.5);
            BlockData[] all = datas.toArray(new BlockData[0]);
            long until = entry.getValue();
            this.fxRun(2, 80, t -> {
               if (System.currentTimeMillis() < until - 600L && victim.isValid()) {
                  return true;
               } else {
                  for (BlockDisplay dx : column) {
                     this.fxKill(dx);
                  }

                  Location at = new Location(w, feet.getX(), groundY + blocks * 0.5, feet.getZ());
                  this.fxDebris(at, all, 16, 0.5, false);
                  w.playSound(at, Sound.BLOCK_STONE_BREAK, 1.5F, 0.6F);
                  return false;
               }
            });
         }
      }
   }

   private void fxWilt(Player p) {
      long now = System.currentTimeMillis();

      for (Entry<UUID, Long> entry : new ArrayList<>(this.wiltedUntil.entrySet())) {
         if (entry.getValue() >= now + 20000L - 1500L
            && Bukkit.getEntity(entry.getKey()) instanceof LivingEntity victim
            && !(victim.getLocation().distanceSquared(p.getLocation()) > 1225.0)) {
            World w = victim.getWorld();
            UUID vid = victim.getUniqueId();
            long until = entry.getValue();
            ItemDisplay rose = this.fxItem(victim.getLocation().add(0.0, victim.getHeight() + 0.5, 0.0), new ItemStack(Material.WITHER_ROSE), 0.55F, true);
            this.fxHelix(victim.getLocation(), victim.getHeight() + 0.6, 0.8, 16, Color.fromRGB(110, 80, 40), Color.fromRGB(120, 200, 80), 2);
            this.emitParticle(w, Particle.BLOCK, victim.getLocation().add(0.0, 1.0, 0.0), 30, 0.4, 0.7, 0.4, 0.0, Material.OAK_LEAVES.createBlockData());
            this.fxRun(
               2,
               410,
               t -> {
                  Long cur = this.wiltedUntil.get(vid);
                  if (victim.isValid() && cur != null && cur == until) {
                     double a = t * 0.12;
                     rose.teleport(victim.getLocation().add(Math.cos(a) * 0.7, victim.getHeight() + 0.5 + Math.sin(t * 0.1) * 0.12, Math.sin(a) * 0.7));
                     if (t < 24 && p.isOnline()) {
                        this.fxStreak(
                           victim.getLocation().add(0.0, 1.0, 0.0), p.getLocation().add(0.0, 1.2, 0.0), Color.fromRGB(110, 190, 70), Color.fromRGB(120, 85, 40)
                        );
                     }

                     if (t % 10 == 0) {
                        this.emitParticle(
                           w,
                           Particle.BLOCK,
                           victim.getLocation().add(0.0, victim.getHeight(), 0.0),
                           3,
                           0.4,
                           0.1,
                           0.4,
                           0.0,
                           Material.OAK_LEAVES.createBlockData()
                        );
                     }

                     return true;
                  } else {
                     this.fxKill(rose);
                     return false;
                  }
               }
            );
         }
      }
   }

   private void fxCurse(Player p) {
      Location eye = p.getEyeLocation();
      RayTraceResult hit = p.getWorld().rayTraceEntities(eye, eye.getDirection(), 40.0, 1.0, e -> e instanceof LivingEntity && this.isEnemy(p, e));
      if (hit != null && hit.getHitEntity() instanceof LivingEntity target) {
         World var7 = target.getWorld();
         this.fxSigil(target.getLocation(), 1.8, 60, Color.fromRGB(150, 60, 220), true);
         ItemDisplay skull = this.fxItem(
            target.getLocation().add(0.0, target.getHeight() + 0.7, 0.0), new ItemStack(Material.WITHER_SKELETON_SKULL), 0.8F, false
         );
         var7.playSound(target.getLocation(), Sound.ENTITY_WITHER_AMBIENT, 0.7F, 0.6F);
         this.fxRun(
            1,
            66,
            t -> {
               if (target.isValid() && t < 62) {
                  skull.teleport(target.getLocation().add(0.0, target.getHeight() + 0.7 + Math.sin(t * 0.15) * 0.12, 0.0));
                  skull.setTransformation(
                     new Transformation(new Vector3f(), new Quaternionf().rotateY(t * 0.18F), new Vector3f(0.8F, 0.8F, 0.8F), new Quaternionf())
                  );
                  if (t % 3 == 0) {
                     this.emitParticle(
                        var7,
                        Particle.SOUL_FIRE_FLAME,
                        target.getLocation().add(Math.cos(t * 0.3) * 1.2, 0.1, Math.sin(t * 0.3) * 1.2),
                        1,
                        0.0,
                        0.05,
                        0.0,
                        0.01
                     );
                  }

                  return true;
               } else {
                  if (skull.isValid()) {
                     this.emitParticle(var7, Particle.SOUL, skull.getLocation(), 24, 0.3, 0.3, 0.3, 0.08);
                  }

                  this.fxKill(skull);
                  return false;
               }
            }
         );
      }
   }

   private void fxMiniVolcano(Player p) {
      World w = p.getWorld();
      Location base = p.getLocation().clone();
      List<BlockDisplay> cone = new ArrayList<>();
      Material[] rock = new Material[]{
         Material.BLACKSTONE, Material.BASALT, Material.BLACKSTONE, Material.COBBLED_DEEPSLATE, Material.POLISHED_BLACKSTONE, Material.SMOOTH_BASALT
      };
      double[] radius = new double[]{3.1, 2.6, 2.1, 1.6, 1.15};
      int floorY = base.getBlockY();
      double cx = base.getBlockX() + 0.5;
      double cz = base.getBlockZ() + 0.5;

      for (int layer = 0; layer < radius.length; layer++) {
         int reach = (int)Math.ceil(radius[layer]);

         for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
               if (dx != 0 || dz != 0) {
                  double dist2 = dx * dx + dz * dz;
                  if (!(dist2 > radius[layer] * radius[layer])) {
                     boolean rim = layer == radius.length - 1 || dist2 > (radius[layer] - 1.0) * (radius[layer] - 1.0) && layer >= 3;
                     boolean vein = !rim && RANDOM.nextDouble() < 0.12;
                     Material m = !rim && !vein ? rock[RANDOM.nextInt(rock.length)] : Material.MAGMA_BLOCK;
                     int from = layer == 0 ? -2 : 0;

                     for (int down = from; down <= 0; down++) {
                        Location at = new Location(w, cx + dx, floorY + layer + down + 0.5, cz + dz);
                        if (down >= 0 || at.getBlock().isPassable()) {
                           BlockDisplay d = this.fxBlock(
                              at.clone().add(0.0, -1.3, 0.0), (down < 0 ? rock[0] : m).createBlockData(), 1.0F, m == Material.MAGMA_BLOCK && down == 0
                           );
                           cone.add(d);
                           int delay = 2 + layer * 3 + RANDOM.nextInt(3);
                           Bukkit.getScheduler().runTaskLater(this, () -> {
                              if (d.isValid()) {
                                 d.teleport(at);
                              }
                           }, delay);
                        }
                     }
                  }
               }
            }
         }
      }

      this.emitParticle(w, Particle.EXPLOSION, base.clone().add(0.0, 1.0, 0.0), 2, 0.5, 0.3, 0.5, 0.0);
      this.fxGroundWave(base, 6.0, 0.5);
      this.fxDebris(
         base, new BlockData[]{Material.BASALT.createBlockData(), Material.BLACKSTONE.createBlockData(), Material.MAGMA_BLOCK.createBlockData()}, 14, 0.7, true
      );
      BlockData[] bombs = new BlockData[]{Material.MAGMA_BLOCK.createBlockData(), Material.BASALT.createBlockData(), Material.BLACKSTONE.createBlockData()};
      this.fxRun(4, 190, t -> {
         if (!p.isOnline() && t > 4) {
            for (BlockDisplay dxx : cone) {
               this.fxKill(dxx);
            }

            return false;
         } else {
            Location crater = base.clone().add(0.0, 5.4, 0.0);
            this.emitParticle(w, Particle.CAMPFIRE_COSY_SMOKE, crater, 2, 0.3, 0.1, 0.3, 0.04);
            this.emitParticle(w, Particle.LAVA, crater, 1, 0.3, 0.1, 0.3, 0.0);
            if (t % 8 == 0) {
               this.fxDebris(crater, new BlockData[]{bombs[RANDOM.nextInt(bombs.length)]}, 1 + RANDOM.nextInt(3), 0.8 + RANDOM.nextDouble() * 0.4, true);
            }

            if (t % 40 == 0) {
               w.playSound(base, Sound.BLOCK_LAVA_POP, 1.0F, 0.7F);
            }

            if (t < 186) {
               return true;
            } else {
               for (BlockDisplay dxxx : cone) {
                  this.fxKill(dxxx);
               }

               this.emitParticle(w, Particle.LARGE_SMOKE, base.clone().add(0.0, 1.5, 0.0), 20, 1.0, 1.0, 1.0, 0.05);
               w.playSound(base, Sound.BLOCK_FIRE_EXTINGUISH, 1.0F, 0.6F);
               return false;
            }
         }
      });
   }

   private void fxEmberTrail(Location pos, int age) {
      double a = age * 1.1;
      Vector perp = new Vector(Math.cos(a), Math.sin(a), 0.0).multiply(0.18);
      this.fxDust(pos.clone().add(perp), Color.fromRGB(255, 170, 40), Color.fromRGB(120, 20, 10), 1.2F);
      this.fxDust(pos.clone().subtract(perp), Color.fromRGB(255, 220, 90), Color.fromRGB(160, 40, 10), 1.0F);
   }

   private void fxEmberBurst(Location pos, boolean onBlock) {
      World w = pos.getWorld();

      for (int i = 0; i < 16; i++) {
         double a = i * Math.PI * 2.0 / 16.0;
         this.fxDust(pos.clone().add(Math.cos(a) * 0.8, 0.05, Math.sin(a) * 0.8), Color.fromRGB(255, 140, 30), Color.fromRGB(90, 20, 10), 1.4F);
      }

      this.fxDebris(pos, new BlockData[]{Material.MAGMA_BLOCK.createBlockData(), Material.BLACKSTONE.createBlockData()}, onBlock ? 5 : 3, 0.35, true);
   }

   private void fxGust(Player p) {
      World w = p.getWorld();
      Location base = p.getLocation();
      double radius = this.param(TheringssmppluginMod.Ability.GUST, "radius", 7.0);
      this.fxGroundWave(base, Math.min(radius, 8.0), 0.7);
      this.fxDebris(base, 10, 0.5);
      this.fxRun(1, 12, t -> {
         for (int arm = 0; arm < 3; arm++) {
            double a = t * 0.5 + arm * Math.PI * 2.0 / 3.0;
            double r = 0.6 + t * 0.5;
            Location l = base.clone().add(Math.cos(a) * r, 0.3 + t * 0.06, Math.sin(a) * r);
            this.fxDust(l, Color.WHITE, Color.fromRGB(150, 220, 255), 1.5F);
            this.emitParticle(w, Particle.CLOUD, l, 1, 0.05, 0.05, 0.05, 0.01);
         }

         return true;
      });

      for (LivingEntity target : this.enemiesNear(p, base, radius)) {
         this.fxRun(2, 110, t -> {
            if (!target.isValid() || target.isDead()) {
               return false;
            } else if (target.isOnGround() && t >= 24) {
               this.fxGroundWave(target.getLocation(), 3.5, 0.5);
               this.fxDebris(target.getLocation(), 8, 0.55);
               return false;
            } else {
               this.emitParticle(w, Particle.CLOUD, target.getLocation().add(0.0, 0.5, 0.0), 1, 0.2, 0.3, 0.2, 0.01);
               return true;
            }
         });
      }
   }

   private void fxWindDash(Player p) {
      World w = p.getWorld();
      Vector dir = p.getEyeLocation().getDirection().normalize();
      Vector u = dir.clone().crossProduct(new Vector(0, 1, 0));
      if (u.lengthSquared() < 1.0E-4) {
         u.setX(1);
      }

      u.normalize();
      Vector v = dir.clone().crossProduct(u).normalize();
      List<Location> rings = new ArrayList<>();
      List<Integer> ages = new ArrayList<>();
      this.fxRun(1, 18, t -> {
         if (!p.isOnline()) {
            return false;
         } else {
            if (t < 10) {
               rings.add(p.getLocation().add(0.0, 1.0, 0.0));
               ages.add(0);
            }

            for (int i = 0; i < rings.size(); i++) {
               int age = ages.get(i);
               if (age <= 7) {
                  double r = 0.4 + age * 0.2;
                  Location c = rings.get(i);

                  for (int k = 0; k < 14; k++) {
                     double a = k * Math.PI * 2.0 / 14.0;
                     Location l = c.clone().add(u.clone().multiply(Math.cos(a) * r)).add(v.clone().multiply(Math.sin(a) * r));
                     this.fxDust(l, Color.WHITE, Color.fromRGB(170, 230, 255), 1.1F);
                  }

                  ages.set(i, age + 1);
               }
            }

            this.emitParticle(w, Particle.CLOUD, p.getLocation().add(0.0, 1.0, 0.0), 3, 0.3, 0.4, 0.3, 0.03);
            if (t == 10) {
               this.emitParticle(w, Particle.SWEEP_ATTACK, p.getLocation().add(0.0, 1.0, 0.0), 3, 0.5, 0.4, 0.5, 0.0);
            }

            return true;
         }
      });
   }

   private void fxWhirlpool(Player p) {
      World w = p.getWorld();
      List<BlockDisplay> shards = new ArrayList<>();
      int layers = 3;
      int per = 8;

      for (int l = 0; l < 3; l++) {
         for (int i = 0; i < 8; i++) {
            shards.add(this.fxBlock(p.getLocation(), (l == 1 ? Material.CYAN_STAINED_GLASS : Material.LIGHT_BLUE_STAINED_GLASS).createBlockData(), 0.5F, true));
         }
      }

      this.emitParticle(w, Particle.SPLASH, p.getLocation().add(0.0, 0.3, 0.0), 60, 2.5, 0.2, 2.5, 0.2);
      this.fxRun(1, 125, t -> {
         if (p.isOnline() && !p.isDead() && t < 120) {
            Location c = p.getLocation();
            double pr = this.param(TheringssmppluginMod.Ability.WHIRLPOOL, "radius", 5.0);

            for (int lx = 0; lx < 3; lx++) {
               double radius = pr * (0.9 - lx * 0.25);
               double height = 0.4 + lx * 0.8;

               for (int ix = 0; ix < 8; ix++) {
                  double a = t * (0.16 + lx * 0.05) + ix * Math.PI * 2.0 / 8.0 + lx;
                  BlockDisplay d = shards.get(lx * 8 + ix);
                  d.teleport(c.clone().add(Math.cos(a) * radius, height, Math.sin(a) * radius));
                  d.setTransformation(this.fxCentered(new Quaternionf().rotateY((float)(-a + (Math.PI / 2))).rotateZ(0.25F), 0.12F, 0.9F, 0.7F));
               }
            }

            return true;
         } else {
            for (BlockDisplay d : shards) {
               if (d.isValid()) {
                  this.emitParticle(w, Particle.SPLASH, d.getLocation(), 6, 0.3, 0.3, 0.3, 0.1);
               }

               this.fxKill(d);
            }

            return false;
         }
      });
   }

   private void fxBubble(Player p) {
      UUID id = p.getUniqueId();
      Long token = this.bubbleUntil.get(id);
      if (token != null) {
         World w = p.getWorld();
         float size = 3.6F;
         ItemStack stack = new ItemStack(Material.PAPER);
         ItemMeta meta = stack.getItemMeta();
         meta.setItemModel(new NamespacedKey("theringssmp", "tide_bubble"));
         stack.setItemMeta(meta);
         ItemDisplay bubble = (ItemDisplay)w.spawn(p.getLocation().add(0.0, 1.0, 0.0), ItemDisplay.class, e -> {
            e.setItemStack(stack);
            e.setItemDisplayTransform(ItemDisplayTransform.FIXED);
            e.setBillboard(Billboard.CENTER);
            e.setBrightness(new Brightness(15, 15));
            e.setPersistent(false);
            e.setTeleportDuration(1);
            e.setViewRange(2.0F);
            e.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(0.3F, 0.3F, 1.0F), new Quaternionf()));
         });
         this.fxEntities.add(bubble);
         w.playSound(p.getLocation(), Sound.BLOCK_BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0F, 1.6F);
         Bukkit.getScheduler().runTaskLater(this, () -> {
            if (bubble.isValid()) {
               bubble.setInterpolationDelay(0);
               bubble.setInterpolationDuration(8);
               bubble.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(3.6F, 3.6F, 1.0F), new Quaternionf()));
            }
         }, 1L);
         this.fxRun(
            1,
            175,
            t -> {
               Long cur = this.bubbleUntil.get(id);
               if (!p.isOnline() || cur == null || !cur.equals(token)) {
                  Location c = p.getLocation().add(0.0, 1.0, 0.0);
                  if (bubble.isValid()) {
                     bubble.setInterpolationDelay(0);
                     bubble.setInterpolationDuration(2);
                     bubble.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(4.68F, 4.68F, 1.0F), new Quaternionf()));
                  }

                  Bukkit.getScheduler().runTaskLater(this, () -> this.fxKill(bubble), 3L);
                  this.emitParticle(w, Particle.BUBBLE_POP, c, 50, 1.4, 1.1, 1.4, 0.06);
                  this.emitParticle(w, Particle.SPLASH, c, 40, 1.2, 1.0, 1.2, 0.2);
                  w.playSound(c, Sound.ENTITY_GENERIC_SPLASH, 0.8F, 1.8F);
                  return false;
               } else if (!bubble.isValid()) {
                  return false;
               } else {
                  bubble.teleport(p.getLocation().add(0.0, 1.0, 0.0));
                  if (t > 10 && t % 2 == 0) {
                     float s = 3.6F * (1.0F + 0.035F * (float)Math.sin(t * 0.25));
                     bubble.setInterpolationDelay(0);
                     bubble.setInterpolationDuration(2);
                     bubble.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(s, s, 1.0F), new Quaternionf()));
                  }

                  if (t % 3 == 0) {
                     double lat = Math.asin(RANDOM.nextDouble() * 2.0 - 1.0);
                     double lon = RANDOM.nextDouble() * Math.PI * 2.0;
                     this.emitParticle(
                        p,
                        Particle.DUST,
                        p.getLocation().add(0.0, 1.0, 0.0).add(Math.cos(lat) * Math.cos(lon) * 1.9, Math.sin(lat) * 1.9, Math.cos(lat) * Math.sin(lon) * 1.9),
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0,
                        new DustOptions(Color.fromRGB(170, 225, 255), 1.0F)
                     );
                  }

                  return true;
               }
            }
         );
      }
   }

   private void fxNaturesTouch(Player p) {
      World w = p.getWorld();
      Location base = p.getLocation();
      this.fxRun(1, 20, t -> {
         if (!p.isOnline()) {
            return false;
         } else {
            Location c = p.getLocation().add(0.0, 1.0, 0.0);

            for (int arm = 0; arm < 5; arm++) {
               double prog = 1.0 - (t + arm * 1.5) / 22.0;
               if (!(prog <= 0.0)) {
                  double a = arm * Math.PI * 2.0 / 5.0 + (1.0 - prog) * 5.0;
                  double r = 5.0 * prog;
                  Location l = new Location(w, base.getX() + Math.cos(a) * r, base.getY() + 0.2 + (1.0 - prog) * 0.8, base.getZ() + Math.sin(a) * r);
                  l = l.clone().add(c.toVector().subtract(base.toVector().add(new Vector(0, 1, 0))).multiply(1.0 - prog));
                  this.fxDust(l, Color.fromRGB(110, 230, 90), Color.fromRGB(255, 255, 150), 1.5F);
                  this.emitParticle(w, Particle.HAPPY_VILLAGER, l, 1, 0.1, 0.1, 0.1, 0.0);
               }
            }

            return true;
         }
      });

      for (Player ally : this.friendsNear(p, base, 10.0)) {
         if (ally != p) {
            this.fxStreak(p.getLocation().add(0.0, 1.2, 0.0), ally.getLocation().add(0.0, 1.2, 0.0), Color.fromRGB(110, 230, 90), Color.fromRGB(255, 255, 160));
            this.fxHelix(ally.getLocation(), 2.2, 0.7, 14, Color.fromRGB(110, 230, 90), Color.fromRGB(255, 255, 160), 2);
         }
      }

      this.fxHelix(base, 3.0, 1.2, 16, Color.fromRGB(120, 220, 80), Color.fromRGB(255, 255, 170), 3);
   }

   private void fxRingOfLife(Player p) {
      World w = p.getWorld();
      ItemDisplay totem = this.fxItem(p.getLocation().add(0.0, 2.6, 0.0), new ItemStack(Material.TOTEM_OF_UNDYING), 0.7F, false);
      w.playSound(p.getLocation(), Sound.ITEM_TOTEM_USE, 0.6F, 1.6F);
      this.fxRun(
         2,
         500,
         t -> {
            if (p.isOnline() && !p.isDead() && t < 496) {
               Location head = p.getLocation().add(0.0, 2.6 + Math.sin(t * 0.08) * 0.12, 0.0);
               totem.teleport(head);
               totem.setTransformation(
                  new Transformation(new Vector3f(), new Quaternionf().rotateY(t * 0.07F), new Vector3f(0.7F, 0.7F, 0.7F), new Quaternionf())
               );

               for (int i = 0; i < 12; i++) {
                  double a = i * Math.PI / 6.0 - t * 0.1;
                  this.fxDust(head.clone().add(Math.cos(a) * 0.55, -0.45, Math.sin(a) * 0.55), Color.fromRGB(255, 225, 90), 1.0F);
               }

               if (t % 40 == 0) {
                  double r = 10.0;

                  for (int i = 0; i < 48; i++) {
                     double a = i * Math.PI * 2.0 / 48.0;
                     this.fxDust(p.getLocation().add(Math.cos(a) * r, 0.15, Math.sin(a) * r), Color.fromRGB(255, 225, 90), Color.fromRGB(120, 255, 140), 1.4F);
                  }

                  this.fxHelix(p.getLocation(), 2.2, 0.9, 10, Color.fromRGB(255, 225, 90), Color.fromRGB(120, 255, 140), 2);
               }

               return true;
            } else {
               if (totem.isValid()) {
                  this.emitParticle(w, Particle.TOTEM_OF_UNDYING, totem.getLocation(), 30, 0.3, 0.3, 0.3, 0.3);
               }

               this.fxKill(totem);
               return false;
            }
         }
      );
   }

   private void fxTheWorld(Player p) {
      World w = p.getWorld();
      Location base = p.getLocation();
      w.playSound(base, Sound.BLOCK_BELL_RESONATE, 1.5F, 0.5F);
      this.fxRun(1, 130, t -> {
         if (t % 2 == 0) {
            double R = 12.0;

            for (int i = 0; i < 72; i++) {
               double a = i * Math.PI * 2.0 / 72.0;
               this.fxDust(base.clone().add(Math.cos(a) * R, 0.15, Math.sin(a) * R), Color.fromRGB(255, 205, 70), 1.5F);
            }

            for (int h = 0; h < 12; h++) {
               double a = h * Math.PI / 6.0;

               for (double r = R - 1.8; r <= R - 0.5; r += 0.45) {
                  this.fxDust(base.clone().add(Math.cos(a) * r, 0.15, Math.sin(a) * r), h % 3 == 0 ? Color.WHITE : Color.fromRGB(255, 225, 130), 1.3F);
               }
            }

            double sec = t * 0.13;
            double min = t * 0.011;

            for (double r = 0.5; r <= R - 2.5; r += 0.55) {
               this.fxDust(base.clone().add(Math.cos(sec) * r, 0.17, Math.sin(sec) * r), Color.fromRGB(255, 80, 60), 1.3F);
            }

            for (double r = 0.5; r <= R * 0.6; r += 0.55) {
               this.fxDust(base.clone().add(Math.cos(min) * r, 0.17, Math.sin(min) * r), Color.fromRGB(255, 235, 170), 1.6F);
            }
         }

         if (t < 16) {
            double r = 2.0 + t * 2.2;

            for (int i = 0; i < 40; i++) {
               double a = i * Math.PI * 2.0 / 40.0;
               this.fxDust(base.clone().add(Math.cos(a) * r, 0.3, Math.sin(a) * r), Color.fromRGB(255, 220, 100), 1.8F);
            }
         }

         return true;
      });
   }

   static {
      for (TheringssmppluginMod.Ring ring : TheringssmppluginMod.Ring.values()) {
         ABILITIES.put(ring, new ArrayList<>());
      }

      for (TheringssmppluginMod.Ability ability : TheringssmppluginMod.Ability.values()) {
         ABILITIES.get(ability.ring).add(ability);
      }

      for (List<TheringssmppluginMod.Ability> list : ABILITIES.values()) {
         list.sort(Comparator.comparingInt(a -> a.slot));
      }

      DISABLED_COMMANDS = ConcurrentHashMap.newKeySet();
      DEFAULT_ENERGY_COOLDOWN_REDUCTION = new double[]{0.0, 5.0, 10.0, 15.0, 20.0};
      MOVE_PARAMS = new EnumMap<>(TheringssmppluginMod.Ability.class);
      RING_PARAMS = new EnumMap<>(TheringssmppluginMod.Ring.class);
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.ENTANGLE, List.of(new TheringssmppluginMod.MoveParam("targets", "Max targets", 3.0, 1.0, 1.0, 20.0)));
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.EARTHQUAKE, List.of(new TheringssmppluginMod.MoveParam("blocks", "Blocks lifted", 5.0, 1.0, 1.0, 20.0)));
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.TIME_PRISON,
         List.of(
            new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 10.0, 1.0, 2.0, 40.0),
            new TheringssmppluginMod.MoveParam("spin", "Arm spin speed", 1.0, 0.1, 0.1, 5.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.TIME_STASIS,
         List.of(
            new TheringssmppluginMod.MoveParam("speed", "Speed level", 3.0, 1.0, 1.0, 10.0),
            new TheringssmppluginMod.MoveParam("haste", "Haste level", 2.0, 1.0, 1.0, 10.0),
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 30.0, 5.0, 5.0, 300.0)
         )
      );
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.WILT, List.of(new TheringssmppluginMod.MoveParam("hearts", "Hearts stolen", 2.0, 0.5, 0.5, 20.0)));
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.GUST, List.of(new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 7.0, 1.0, 2.0, 30.0)));
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.WHIRLPOOL, List.of(new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 5.0, 1.0, 2.0, 30.0)));
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.MINI_VOLCANO, List.of(new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 10.0, 1.0, 2.0, 40.0)));
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.FIRE_SHOT, List.of(new TheringssmppluginMod.MoveParam("rocks", "Fire rocks", 4.0, 1.0, 1.0, 20.0)));
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.ICE_AGE,
         List.of(
            new TheringssmppluginMod.MoveParam("radius", "Storm radius (blocks)", 20.0, 1.0, 5.0, 150.0),
            new TheringssmppluginMod.MoveParam("seconds", "Storm lasts (s)", 45.0, 5.0, 5.0, 7200.0),
            new TheringssmppluginMod.MoveParam("spikeSeconds", "Spikes keep erupting for (s)", 15.0, 5.0, 0.0, 600.0),
            new TheringssmppluginMod.MoveParam("freezeTrees", "Icy blocks (0 off, 1 wool + ice, 2 frosted models)", 2.0, 1.0, 0.0, 2.0),
            new TheringssmppluginMod.MoveParam("frostBlockLimit", "Most frosted blocks at once", 3000.0, 500.0, 0.0, 20000.0),
            new TheringssmppluginMod.MoveParam("visualOnly", "Screen-only: replace no real blocks (1 = on)", 1.0, 1.0, 0.0, 1.0)
         )
      );
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.ICE_WALK, List.of(new TheringssmppluginMod.MoveParam("flySpeed", "Fly speed", 0.14, 0.02, 0.02, 1.0)));
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.EXP_THROW, List.of(new TheringssmppluginMod.MoveParam("levelCost", "Levels spent", 1.0, 1.0, 0.0, 30.0)));
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.DUMB_WAYS,
         List.of(
            new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 12.0, 1.0, 2.0, 40.0),
            new TheringssmppluginMod.MoveParam("rounds", "Rounds of accidents", 10.0, 1.0, 1.0, 60.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.GAMBLING_RUSH, List.of(new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 12.0, 1.0, 2.0, 40.0))
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.CURSE,
         List.of(
            new TheringssmppluginMod.MoveParam("ticks", "Damage ticks", 3.0, 1.0, 1.0, 20.0),
            new TheringssmppluginMod.MoveParam("hearts", "Total hearts", 1.5, 0.5, 0.5, 20.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.SPIRIT_REALM,
         List.of(
            new TheringssmppluginMod.MoveParam("maxMobs", "Mobs you can store", 3.0, 1.0, 1.0, 10.0),
            new TheringssmppluginMod.MoveParam("turnChance", "Turn-on-you chance (%)", 20.0, 5.0, 0.0, 100.0)
         )
      );
      MOVE_PARAMS.put(TheringssmppluginMod.Ability.FROST_PRISON, List.of(new TheringssmppluginMod.MoveParam("seconds", "Frozen for (s)", 5.0, 1.0, 1.0, 60.0)));
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.VINE_PULL,
         List.of(
            new TheringssmppluginMod.MoveParam("grappleRange", "Grapple range (blocks)", 25.0, 5.0, 5.0, 80.0),
            new TheringssmppluginMod.MoveParam("pullRange", "Enemy yank range (blocks)", 15.0, 5.0, 3.0, 60.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.THE_WORLD,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Time stopped (s)", 6.0, 1.0, 1.0, 30.0),
            new TheringssmppluginMod.MoveParam("chunks", "Radius (chunks)", 9.0, 1.0, 1.0, 16.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.RING_OF_LIFE,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 25.0, 5.0, 5.0, 120.0),
            new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 10.0, 1.0, 2.0, 40.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.NATURES_TOUCH,
         List.of(
            new TheringssmppluginMod.MoveParam("radius", "Drain radius (blocks)", 5.0, 1.0, 2.0, 20.0),
            new TheringssmppluginMod.MoveParam("healHearts", "Max hearts healed", 4.0, 0.5, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("allyRadius", "Teammate radius (blocks)", 10.0, 1.0, 2.0, 40.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.PROTEIN_SHAKE,
         List.of(
            new TheringssmppluginMod.MoveParam("bonusDamage", "Bonus damage", 2.0, 0.5, 0.5, 20.0),
            new TheringssmppluginMod.MoveParam("armorPercent", "Armor bonus (%)", 20.0, 5.0, 0.0, 200.0),
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 30.0, 5.0, 5.0, 300.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.QUICK_HANDS,
         List.of(
            new TheringssmppluginMod.MoveParam("level", "Haste level", 2.0, 1.0, 1.0, 10.0),
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 30.0, 5.0, 5.0, 300.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.FLASH_STEP,
         List.of(
            new TheringssmppluginMod.MoveParam("charges", "Charges", 2.0, 1.0, 1.0, 6.0),
            new TheringssmppluginMod.MoveParam("recharge", "Recharge per charge (s)", 10.0, 1.0, 1.0, 120.0),
            new TheringssmppluginMod.MoveParam("delay", "Delay before the teleport (s)", 1.0, 0.25, 0.25, 5.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.WIND_DASH,
         List.of(
            new TheringssmppluginMod.MoveParam("speed", "Dash speed", 1.9, 0.1, 0.5, 5.0),
            new TheringssmppluginMod.MoveParam("dashTicks", "Dash length (ticks)", 10.0, 1.0, 2.0, 40.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.MAPLE_SYRUP, List.of(new TheringssmppluginMod.MoveParam("range", "Throw range (blocks)", 25.0, 5.0, 5.0, 80.0))
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.HEAVY_LIFT,
         List.of(
            new TheringssmppluginMod.MoveParam("range", "Reach (blocks)", 12.0, 1.0, 3.0, 40.0),
            new TheringssmppluginMod.MoveParam("seconds", "Lifted for (s)", 3.0, 0.5, 1.0, 15.0),
            new TheringssmppluginMod.MoveParam("slowSeconds", "Slowness + Weakness after (s)", 30.0, 5.0, 0.0, 300.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.BUBBLE_SHIELD,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 8.0, 1.0, 2.0, 60.0),
            new TheringssmppluginMod.MoveParam("maxHits", "Hits before it pops", 7.0, 1.0, 1.0, 30.0),
            new TheringssmppluginMod.MoveParam("maxFullHits", "Full hits before it pops", 5.0, 1.0, 1.0, 30.0)
         )
      );

      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.SHADOWSTEP,
         List.of(
            new TheringssmppluginMod.MoveParam("range", "Target range (blocks)", 20.0, 1.0, 1.0, 50.0),
            new TheringssmppluginMod.MoveParam("blink", "Blink distance (blocks)", 10.0, 1.0, 1.0, 50.0),
            new TheringssmppluginMod.MoveParam("invisSeconds", "Invisible for (s)", 2.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Speed level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("speedSeconds", "Speed lasts (s)", 3.0, 1.0, 1.0, 60.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.VEIL_OF_NIGHT,
         List.of(
            new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 8.0, 1.0, 1.0, 50.0),
            new TheringssmppluginMod.MoveParam("blindSeconds", "Blindness lasts (s)", 4.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("slownessLevel", "Enemy Slowness level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("seconds", "Your invisibility lasts (s)", 5.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Your Speed level (0 = off)", 2.0, 1.0, 0.0, 10.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.ECLIPSE,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 30.0, 1.0, 1.0, 300.0),
            new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 20.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("slownessLevel", "Enemy Slowness level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Your Speed level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("backstabBonus", "Backstab bonus damage (%)", 100.0, 10.0, 0.0, 500.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.VENOM_SPIT,
         List.of(
            new TheringssmppluginMod.MoveParam("range", "Range (blocks)", 25.0, 1.0, 1.0, 80.0),
            new TheringssmppluginMod.MoveParam("poisonLevel", "Poison level (0 = off)", 3.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("poisonSeconds", "Poison lasts (s)", 6.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("slowLevel", "Slowness level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("slowSeconds", "Slowness lasts (s)", 3.0, 1.0, 1.0, 60.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.TOXIC_CLOUD,
         List.of(
            new TheringssmppluginMod.MoveParam("radius", "Cloud radius (blocks)", 6.0, 1.0, 1.0, 20.0),
            new TheringssmppluginMod.MoveParam("distance", "Distance in front of you (blocks)", 4.0, 1.0, 0.0, 20.0),
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 5.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("poisonLevel", "Poison level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("weaknessLevel", "Weakness level (0 = off)", 1.0, 1.0, 0.0, 10.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.PLAGUE,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 30.0, 1.0, 1.0, 300.0),
            new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 15.0, 1.0, 1.0, 50.0),
            new TheringssmppluginMod.MoveParam("poisonLevel", "Enemy Poison level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("witherLevel", "Enemy Wither level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Your Speed level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("regenLevel", "Your Regeneration level (0 = off)", 1.0, 1.0, 0.0, 10.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.BLOOD_PACT,
         List.of(
            new TheringssmppluginMod.MoveParam("costHearts", "Hearts sacrificed", 3.0, 0.5, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 10.0, 1.0, 1.0, 120.0),
            new TheringssmppluginMod.MoveParam("strengthLevel", "Strength level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Speed level (0 = off)", 2.0, 1.0, 0.0, 10.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.CRIMSON_LASH,
         List.of(
            new TheringssmppluginMod.MoveParam("range", "Range (blocks)", 12.0, 1.0, 1.0, 50.0),
            new TheringssmppluginMod.MoveParam("healHearts", "Hearts healed", 3.0, 0.5, 0.0, 20.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.BLOODMOON,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 30.0, 1.0, 1.0, 300.0),
            new TheringssmppluginMod.MoveParam("lifesteal", "Lifesteal (% of damage)", 50.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("strengthLevel", "Strength level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("resistanceLevel", "Resistance level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("radius", "Enemies glow within (blocks)", 20.0, 1.0, 1.0, 60.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.SHARD_BARRIER,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 5.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("reduction", "Damage cut (%)", 60.0, 5.0, 0.0, 100.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.PRISM_BURST,
         List.of(
            new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 7.0, 1.0, 1.0, 30.0),
            new TheringssmppluginMod.MoveParam("absorptionLevel", "Absorption level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("absorptionSeconds", "Absorption lasts (s)", 6.0, 1.0, 1.0, 120.0),
            new TheringssmppluginMod.MoveParam("slowSeconds", "Enemy Slowness lasts (s)", 2.0, 1.0, 1.0, 30.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.DIAMOND_FORTRESS,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Lasts (s)", 30.0, 1.0, 1.0, 300.0),
            new TheringssmppluginMod.MoveParam("reduction", "Damage cut (%)", 70.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("reflectPercent", "Melee damage reflected (%)", 50.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("resistanceLevel", "Resistance level (0 = off)", 3.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("absorptionLevel", "Absorption level (0 = off)", 4.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("slownessLevel", "Your Slowness level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("auraRadius", "Thorn aura radius (blocks)", 4.0, 1.0, 1.0, 15.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.RADIANT_FLASH,
         List.of(
            new TheringssmppluginMod.MoveParam("radius", "Radius (blocks)", 10.0, 1.0, 1.0, 40.0),
            new TheringssmppluginMod.MoveParam("blindSeconds", "Blindness lasts (s)", 3.0, 1.0, 1.0, 30.0),
            new TheringssmppluginMod.MoveParam("glowSeconds", "Glowing lasts (s)", 5.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Your Speed level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("speedSeconds", "Speed lasts (s)", 3.0, 1.0, 1.0, 60.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.HEALING_LIGHT,
         List.of(
            new TheringssmppluginMod.MoveParam("healHearts", "Hearts healed", 5.0, 0.5, 0.0, 20.0),
            new TheringssmppluginMod.MoveParam("regenLevel", "Regeneration level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("regenSeconds", "Regeneration lasts (s)", 5.0, 1.0, 1.0, 60.0)
         )
      );
      MOVE_PARAMS.put(
         TheringssmppluginMod.Ability.SOLAR_ZENITH,
         List.of(
            new TheringssmppluginMod.MoveParam("seconds", "Lasts until Supernova (s)", 30.0, 1.0, 1.0, 300.0),
            new TheringssmppluginMod.MoveParam("radius", "Burn radius (blocks)", 12.0, 1.0, 1.0, 40.0),
            new TheringssmppluginMod.MoveParam("novaRadius", "Supernova radius (blocks)", 10.0, 1.0, 1.0, 40.0),
            new TheringssmppluginMod.MoveParam("regenLevel", "Your Regeneration level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Your Speed level (0 = off)", 2.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("strengthLevel", "Your Strength level (0 = off)", 1.0, 1.0, 0.0, 10.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.SHADOW,
         List.of(
            new TheringssmppluginMod.MoveParam("nightVision", "Night vision (1 on, 0 off)", 1.0, 1.0, 0.0, 1.0),
            new TheringssmppluginMod.MoveParam("sneakSpeed", "Speed level while sneaking (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("backstabBonus", "Backstab bonus damage (%)", 40.0, 5.0, 0.0, 300.0),
            new TheringssmppluginMod.MoveParam("darkReduction", "Less damage in the dark (%)", 15.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("darkLight", "Counts as dark below light level", 7.0, 1.0, 0.0, 15.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.VENOM,
         List.of(
            new TheringssmppluginMod.MoveParam("touchPoisonLevel", "Toxic Touch poison level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("touchSeconds", "Toxic Touch poison lasts (s)", 4.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("bloodChance", "Venomous Blood chance (%)", 25.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("bloodPoisonLevel", "Venomous Blood poison level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("bloodSeconds", "Venomous Blood poison lasts (s)", 3.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("paceRange", "Predator's Pace range (0 = off)", 10.0, 1.0, 0.0, 40.0),
            new TheringssmppluginMod.MoveParam("paceSpeed", "Predator's Pace Speed level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("antivenomRegen", "Antivenom Regeneration level (0 = off)", 1.0, 1.0, 0.0, 10.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.BLOOD,
         List.of(
            new TheringssmppluginMod.MoveParam("lifesteal", "Lifesteal (% of damage)", 15.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("killHealHearts", "Hearts healed on a kill", 2.0, 0.5, 0.0, 20.0),
            new TheringssmppluginMod.MoveParam("killStrengthLevel", "Strength on a kill (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("killStrengthSeconds", "Kill Strength lasts (s)", 5.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("lowHealth", "Low health below (% of max)", 50.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("resolveReduction", "Less damage at low health (%)", 10.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("frenzySpeed", "Speed at low health (0 = off)", 1.0, 1.0, 0.0, 10.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.CRYSTAL,
         List.of(
            new TheringssmppluginMod.MoveParam("resistanceLevel", "Resistance level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("hasteLevel", "Haste level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("projectileReduction", "Less projectile damage (%)", 30.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("reflectChance", "Reflect chance (%)", 20.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("reflectPercent", "Damage reflected (%)", 30.0, 5.0, 0.0, 100.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.SOLAR,
         List.of(
            new TheringssmppluginMod.MoveParam("regenLevel", "Daylight Regeneration level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Daylight Speed level (0 = off)", 1.0, 1.0, 0.0, 10.0),
            new TheringssmppluginMod.MoveParam("undeadBonus", "Bonus damage to undead (%)", 30.0, 5.0, 0.0, 300.0),
            new TheringssmppluginMod.MoveParam("purify", "Purify bad effects (1 on, 0 off)", 1.0, 1.0, 0.0, 1.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.CRYO,
         List.of(
            new TheringssmppluginMod.MoveParam("procChance", "Freezing chance (%)", 5.0, 5.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("procCooldown", "Freezing cooldown (s)", 5.0, 1.0, 0.0, 120.0),
            new TheringssmppluginMod.MoveParam("freezeSeconds", "Freezing lasts (s)", 4.0, 1.0, 1.0, 30.0)
         )
      );

      RING_PARAMS.put(
         TheringssmppluginMod.Ring.CYCLONE,
         List.of(
            new TheringssmppluginMod.MoveParam("doubleJumpCooldown", "Double jump cooldown (s)", 10.0, 1.0, 0.0, 120.0),
            new TheringssmppluginMod.MoveParam("doubleJumpForward", "Double jump forward power", 1.5, 0.1, 0.0, 5.0),
            new TheringssmppluginMod.MoveParam("doubleJumpHeight", "Double jump height power", 0.95, 0.05, 0.2, 3.0),
            new TheringssmppluginMod.MoveParam("elySeconds", "Wings last (s)", 8.0, 1.0, 1.0, 120.0),
            new TheringssmppluginMod.MoveParam("elyCooldown", "Wings cooldown (s)", 10.0, 1.0, 0.0, 300.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.VERDANT,
         List.of(
            new TheringssmppluginMod.MoveParam("procChance", "Poison chance (%)", 5.0, 1.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("procCooldown", "Poison cooldown (s)", 5.0, 1.0, 0.0, 120.0),
            new TheringssmppluginMod.MoveParam("poisonSeconds", "Poison lasts (s)", 2.0, 1.0, 1.0, 60.0),
            new TheringssmppluginMod.MoveParam("growCooldown", "Tall grass cooldown (s)", 10.0, 1.0, 0.0, 300.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.HEX,
         List.of(
            new TheringssmppluginMod.MoveParam("phaseChance", "Phase-through chance (%)", 10.0, 1.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("phaseCooldown", "Phase cooldown (s)", 3.0, 1.0, 0.0, 120.0),
            new TheringssmppluginMod.MoveParam("potionChance", "Random potion chance (%)", 5.0, 1.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("potionCooldown", "Random potion cooldown (s)", 5.0, 1.0, 0.0, 120.0),
            new TheringssmppluginMod.MoveParam("askMode", "Offer new kills (0 never, 1 when full, 2 always)", 1.0, 1.0, 0.0, 2.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.TIDE,
         List.of(
            new TheringssmppluginMod.MoveParam("dolphinLevel", "Dolphin's Grace level", 1.0, 1.0, 1.0, 5.0),
            new TheringssmppluginMod.MoveParam("swordSpeed", "Trident attack speed bonus", 0.5, 0.1, 0.0, 4.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.TIME,
         List.of(
            new TheringssmppluginMod.MoveParam("procChance", "Slow / fatigue chance (%)", 5.0, 1.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("procCooldown", "Slow / fatigue cooldown (s)", 5.0, 1.0, 0.0, 120.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.VOLCANIC,
         List.of(
            new TheringssmppluginMod.MoveParam("procChance", "Ignite chance (%)", 5.0, 1.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("procCooldown", "Ignite cooldown (s)", 5.0, 1.0, 0.0, 120.0),
            new TheringssmppluginMod.MoveParam("burnSeconds", "Burn time (s)", 4.0, 1.0, 1.0, 60.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.SURGE,
         List.of(
            new TheringssmppluginMod.MoveParam("procChance", "Lightning chance (%)", 5.0, 1.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("procCooldown", "Lightning cooldown (s)", 5.0, 1.0, 0.0, 120.0),
            new TheringssmppluginMod.MoveParam("lightningHearts", "Lightning damage (hearts)", 2.0, 0.5, 0.0, 20.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.FORTUNE,
         List.of(
            new TheringssmppluginMod.MoveParam("oreChance", "Double ore chance (%)", 5.0, 1.0, 0.0, 100.0),
            new TheringssmppluginMod.MoveParam("oreCooldown", "Double ore cooldown (s)", 2.0, 1.0, 0.0, 120.0),
            new TheringssmppluginMod.MoveParam("expMultiplier", "Experience multiplier", 1.5, 0.25, 1.0, 10.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.TITAN,
         List.of(
            new TheringssmppluginMod.MoveParam("lowHealthBonus", "Max low-health damage bonus (%)", 40.0, 5.0, 0.0, 300.0),
            new TheringssmppluginMod.MoveParam("chain3Mult", "Crit chain 3+ damage multiplier", 1.2, 0.05, 1.0, 3.0),
            new TheringssmppluginMod.MoveParam("chain5Mult", "Crit chain 5+ damage multiplier", 1.3, 0.05, 1.0, 3.0)
         )
      );
      RING_PARAMS.put(
         TheringssmppluginMod.Ring.HARMONY,
         List.of(
            new TheringssmppluginMod.MoveParam("regenLevel", "Regeneration level", 1.0, 1.0, 1.0, 5.0),
            new TheringssmppluginMod.MoveParam("speedLevel", "Speed level", 1.0, 1.0, 1.0, 5.0)
         )
      );
      PROC_PARAMS = Map.of(
         "verdant",
         new String[]{"VERDANT", "procChance", "procCooldown"},
         "time",
         new String[]{"TIME", "procChance", "procCooldown"},
         "volcanic",
         new String[]{"VOLCANIC", "procChance", "procCooldown"},
         "surge_lightning",
         new String[]{"SURGE", "procChance", "procCooldown"},
         "fortune_ore",
         new String[]{"FORTUNE", "oreChance", "oreCooldown"},
         "hex_phase",
         new String[]{"HEX", "phaseChance", "phaseCooldown"},
         "hex_potion",
         new String[]{"HEX", "potionChance", "potionCooldown"},
         "cryo",
         new String[]{"CRYO", "procChance", "procCooldown"}
      );
      GRASSY = EnumSet.of(Material.GRASS_BLOCK, Material.DIRT, Material.PODZOL, Material.COARSE_DIRT, Material.ROOTED_DIRT, Material.MOSS_BLOCK);
      UNDEAD = EnumSet.of(
         EntityType.ZOMBIE,
         EntityType.ZOMBIE_VILLAGER,
         EntityType.HUSK,
         EntityType.DROWNED,
         EntityType.SKELETON,
         EntityType.STRAY,
         EntityType.BOGGED,
         EntityType.WITHER_SKELETON,
         EntityType.WITHER,
         EntityType.PHANTOM,
         EntityType.ZOGLIN,
         EntityType.ZOMBIFIED_PIGLIN,
         EntityType.SKELETON_HORSE,
         EntityType.ZOMBIE_HORSE
      );
      CROP_BLOCKS = EnumSet.of(
         Material.WHEAT,
         Material.CARROTS,
         Material.POTATOES,
         Material.BEETROOTS,
         Material.NETHER_WART,
         Material.SWEET_BERRY_BUSH,
         Material.COCOA,
         Material.MELON_STEM,
         Material.PUMPKIN_STEM,
         Material.TORCHFLOWER_CROP
      );
      NEGATIVE_EFFECTS = new PotionEffectType[]{
         PotionEffectType.POISON,
         PotionEffectType.WITHER,
         PotionEffectType.SLOWNESS,
         PotionEffectType.WEAKNESS,
         PotionEffectType.MINING_FATIGUE,
         PotionEffectType.BLINDNESS,
         PotionEffectType.NAUSEA,
         PotionEffectType.HUNGER,
         PotionEffectType.LEVITATION,
         PotionEffectType.DARKNESS,
         PotionEffectType.UNLUCK,
         PotionEffectType.BAD_OMEN
      };
      REEL_LOCK = new int[]{26, 36, 46};
      FORTUNE_BUFF_NAMES = new String[]{"Speed III", "Regeneration V", "Resistance II"};
      HEX_EFFECTS = new PotionEffectType[]{
         PotionEffectType.DARKNESS,
         PotionEffectType.BLINDNESS,
         PotionEffectType.WITHER,
         PotionEffectType.POISON,
         PotionEffectType.WEAKNESS,
         PotionEffectType.SLOWNESS
      };
      SURFBOARD_WOOD = new float[][]{
         {0.0546875F, 0.0F, 0.0F, 0.14046875F, 0.0F, 0.875F, 0.0F, 0.4375F, 0.0F, 0.0F, 0.65625F, -0.3281836F, 0.0F, 0.0F, 0.0F, 1.0F},
         {0.0546875F, 0.0F, 0.0F, 0.14046875F, 0.0F, 0.875F, 0.0F, 1.3125F, 0.0F, 0.0F, 0.7109375F, -0.35552734F, 0.0F, 0.0F, 0.0F, 1.0F},
         {0.0546875F, 0.0F, 0.0F, 0.14046875F, 0.0F, 0.875F, 0.0F, 2.1875F, 0.0F, 0.0F, 0.65625F, -0.3281836F, 0.0F, 0.0F, 0.0F, 1.0F},
         {
               0.0F,
               -0.24609375F,
               0.23680381F,
               -0.07390625F,
               0.0F,
               0.42624688F,
               0.13671875F,
               2.3433595F,
               -0.049875F,
               0.0F,
               0.0F,
               0.025097672F,
               0.0F,
               0.0F,
               0.0F,
               1.0F
         },
         {0.0F, 0.0F, 0.2734375F, -0.105624996F, 0.0F, 0.4921875F, 0.0F, 2.4335938F, -0.0546875F, 0.0F, 0.0F, 0.027285172F, 0.0F, 0.0F, 0.0F, 1.0F},
         {
               0.0F,
               -0.08203125F,
               0.18944305F,
               -7.81229E-5F,
               0.0F,
               0.14208229F,
               0.109375F,
               2.2197657F,
               -0.0546875F,
               0.0F,
               0.0F,
               0.027285172F,
               0.0F,
               0.0F,
               0.0F,
               1.0F
         },
         {0.0F, -0.08203125F, 0.094721526F, 0.0825F, 0.0F, 0.14208229F, 0.0546875F, 2.0770311F, -0.0546875F, 0.0F, 0.0F, 0.027285172F, 0.0F, 0.0F, 0.0F, 1.0F},
         {0.0F, 0.0F, 0.109375F, 0.031093752F, 0.0F, 0.4921875F, 0.0F, 2.1601562F, -0.0608125F, 0.0F, 0.0F, 0.030566422F, 0.0F, 0.0F, 0.0F, 1.0F},
         {0.0546875F, 0.0F, 0.0F, 0.14046875F, 0.0F, 0.4375F, 0.0F, 3.0625F, 0.0F, 0.0F, 0.4375F, -0.21880858F, 0.0F, 0.0F, 0.0F, 1.0F},
         {0.0546875F, 0.0F, 0.0F, 0.14046875F, 0.0F, 0.4375F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4375F, -0.21880858F, 0.0F, 0.0F, 0.0F, 1.0F}
      };
      SURFBOARD_WAVES = new float[][]{
         {0.0F, 0.0F, 0.875F, 0.19570313F, 0.06394671F, 2.187167F, 0.0F, 1.09375F, -3.6635044F, 0.03817714F, 0.0F, 0.045332048F, 0.0F, 0.0F, 0.0F, 1.0F},
         {0.0F, 0.0F, 0.875F, 0.19570313F, 0.0F, 2.1875F, 0.0F, 1.5859375F, -3.6640625F, 0.0F, 0.0F, 0.045332048F, 0.0F, 0.0F, 0.0F, 1.0F}
      };
      METEOR_EMBER = new TheringssmppluginMod.MeteorType(Material.MAGMA_BLOCK, 0.9F, new Material[0], 0, 0.0F, 0.0F, 3.0, 2.0, 16, 0, 34, false);
      METEOR_PEBBLE = new TheringssmppluginMod.MeteorType(Material.MAGMA_BLOCK, 0.7F, new Material[0], 0, 0.0F, 0.0F, 2.0, 1.6, 14, 0, 0, false);
      METEORS = new TheringssmppluginMod.MeteorType[]{
         METEOR_EMBER,
         new TheringssmppluginMod.MeteorType(
            Material.MAGMA_BLOCK,
            2.2F,
            new Material[]{Material.BLACKSTONE, Material.NETHERRACK, Material.OBSIDIAN, Material.MAGMA_BLOCK, Material.BASALT},
            5,
            0.6F,
            1.2F,
            6.0,
            4.0,
            22,
            0,
            28,
            false
         ),
         new TheringssmppluginMod.MeteorType(
            Material.MAGMA_BLOCK,
            2.6F,
            new Material[]{Material.RED_NETHER_BRICKS, Material.NETHER_WART_BLOCK, Material.SHROOMLIGHT, Material.MAGMA_BLOCK},
            6,
            0.5F,
            1.1F,
            8.0,
            4.5,
            18,
            100,
            12,
            false
         ),
         new TheringssmppluginMod.MeteorType(
            Material.BLACKSTONE,
            3.2F,
            new Material[]{Material.POLISHED_BLACKSTONE, Material.BASALT, Material.NETHERRACK, Material.MAGMA_BLOCK},
            6,
            0.8F,
            1.4F,
            9.0,
            5.0,
            26,
            0,
            12,
            false
         ),
         new TheringssmppluginMod.MeteorType(Material.MAGMA_BLOCK, 0.7F, new Material[0], 0, 0.0F, 0.0F, 2.0, 1.6, 14, 0, 10, true),
         new TheringssmppluginMod.MeteorType(
            Material.OBSIDIAN,
            4.0F,
            new Material[]{Material.CRYING_OBSIDIAN, Material.OBSIDIAN, Material.MAGMA_BLOCK, Material.BLACKSTONE},
            8,
            0.9F,
            1.6F,
            12.0,
            6.5,
            30,
            0,
            4,
            false
         )
      };
      MONSTER_NAMES = new String[]{"Pounce", "Screech", "Glitch Step"};
      MONSTER_COOLDOWN_MS = new long[]{4000L, 8000L, 6000L};
      ICY_GROUND = EnumSet.of(
         Material.ICE, Material.PACKED_ICE, Material.BLUE_ICE, Material.FROSTED_ICE, Material.SNOW_BLOCK, Material.SNOW, Material.POWDER_SNOW
      );
      FROST_BLOCK_NAMES = new String[]{
         "OAK_LOG",
         "STRIPPED_OAK_LOG",
         "OAK_WOOD",
         "STRIPPED_OAK_WOOD",
         "OAK_PLANKS",
         "SPRUCE_LOG",
         "STRIPPED_SPRUCE_LOG",
         "SPRUCE_WOOD",
         "STRIPPED_SPRUCE_WOOD",
         "SPRUCE_PLANKS",
         "BIRCH_LOG",
         "STRIPPED_BIRCH_LOG",
         "BIRCH_WOOD",
         "STRIPPED_BIRCH_WOOD",
         "BIRCH_PLANKS",
         "JUNGLE_LOG",
         "STRIPPED_JUNGLE_LOG",
         "JUNGLE_WOOD",
         "STRIPPED_JUNGLE_WOOD",
         "JUNGLE_PLANKS",
         "ACACIA_LOG",
         "STRIPPED_ACACIA_LOG",
         "ACACIA_WOOD",
         "STRIPPED_ACACIA_WOOD",
         "ACACIA_PLANKS",
         "DARK_OAK_LOG",
         "STRIPPED_DARK_OAK_LOG",
         "DARK_OAK_WOOD",
         "STRIPPED_DARK_OAK_WOOD",
         "DARK_OAK_PLANKS",
         "MANGROVE_LOG",
         "STRIPPED_MANGROVE_LOG",
         "MANGROVE_WOOD",
         "STRIPPED_MANGROVE_WOOD",
         "MANGROVE_PLANKS",
         "CHERRY_LOG",
         "STRIPPED_CHERRY_LOG",
         "CHERRY_WOOD",
         "STRIPPED_CHERRY_WOOD",
         "CHERRY_PLANKS",
         "PALE_OAK_LOG",
         "STRIPPED_PALE_OAK_LOG",
         "PALE_OAK_WOOD",
         "STRIPPED_PALE_OAK_WOOD",
         "PALE_OAK_PLANKS",
         "CRIMSON_STEM",
         "STRIPPED_CRIMSON_STEM",
         "CRIMSON_HYPHAE",
         "STRIPPED_CRIMSON_HYPHAE",
         "CRIMSON_PLANKS",
         "WARPED_STEM",
         "STRIPPED_WARPED_STEM",
         "WARPED_HYPHAE",
         "STRIPPED_WARPED_HYPHAE",
         "WARPED_PLANKS",
         "OAK_LEAVES",
         "SPRUCE_LEAVES",
         "BIRCH_LEAVES",
         "JUNGLE_LEAVES",
         "ACACIA_LEAVES",
         "DARK_OAK_LEAVES",
         "MANGROVE_LEAVES",
         "PALE_OAK_LEAVES",
         "CHERRY_LEAVES",
         "AZALEA_LEAVES",
         "FLOWERING_AZALEA_LEAVES",
         "COBBLESTONE",
         "MOSSY_COBBLESTONE",
         "STONE_BRICKS",
         "MOSSY_STONE_BRICKS",
         "CRACKED_STONE_BRICKS",
         "POLISHED_ANDESITE",
         "POLISHED_DIORITE",
         "POLISHED_GRANITE",
         "COBBLED_DEEPSLATE",
         "POLISHED_DEEPSLATE",
         "DEEPSLATE_BRICKS",
         "DEEPSLATE_TILES",
         "BRICKS",
         "NETHER_BRICKS",
         "SMOOTH_STONE",
         "OBSIDIAN",
         "TUFF_BRICKS",
         "POLISHED_TUFF",
         "MUD_BRICKS"
      };
      FROST_BLOCKS = EnumSet.noneOf(Material.class);

      for (String name : FROST_BLOCK_NAMES) {
         Material m = Material.matchMaterial(name);
         if (m != null) {
            FROST_BLOCKS.add(m);
         }
      }

      EXTRA_RINGS = EnumSet.of(TheringssmppluginMod.Ring.POMNI, TheringssmppluginMod.Ring.PSYCHIC);
      LEVEL_MODEL_RINGS = EnumSet.of(
         TheringssmppluginMod.Ring.CRYO,
         TheringssmppluginMod.Ring.HARMONY,
         TheringssmppluginMod.Ring.HEX,
         TheringssmppluginMod.Ring.TIDE,
         TheringssmppluginMod.Ring.TIME,
         TheringssmppluginMod.Ring.VOLCANIC,
         TheringssmppluginMod.Ring.CYCLONE,
         TheringssmppluginMod.Ring.FORTUNE,
         TheringssmppluginMod.Ring.SURGE,
         TheringssmppluginMod.Ring.TITAN,
         TheringssmppluginMod.Ring.VERDANT
      );
      RING_LINES = new TheringssmppluginMod.Ring[][]{};
      PROTECTED_COMMANDS = Set.of("ringsmodmenu", "ringcommands");
      RECIPE_GRID = new int[]{1, 2, 3, 10, 11, 12, 19, 20, 21};
   }

   boolean isEnemy(Player var1, Entity var2) {
      return this.isEnemy$orig(var1, var2) & RingDamage.notProtected(var2);
   }

   void emitParticleV(World var1, Particle var2, Location var3, int var4, double var5, double var7, double var9, double var11) {
      IceAgeFx.emit(var1, var2, var3, var4, var5, var7, var9, var11, this.particleIntensity);
   }

   static enum Ability {
      ENTANGLE(TheringssmppluginMod.Ring.VERDANT, 1, "Entangle", 10000L, "Vines root up to 3 enemies near where you look in place for 3s"),
      VINE_PULL(
         TheringssmppluginMod.Ring.VERDANT,
         2,
         "Vine Pull",
         10000L,
         "Lash out with a vine. Hit an enemy within 15 blocks to yank it to you, or hit a block (up to 25 blocks) to grapple yourself to it"
      ),
      EARTHQUAKE(
         TheringssmppluginMod.Ring.VERDANT,
         3,
         "Earthquake (Ultimate)",
         10000L,
         "Shake the ground and lift up to 5 blocks around you. Punch (left-click) to hurl them at enemies for 1.5 hearts each. No stun and no screen shake"
      ),
      FROST_PRISON(TheringssmppluginMod.Ring.CRYO, 1, "Frost Prison", 10000L, "Encase an enemy in ice for 5s. Like a cobweb, but they can't escape"),
      ICE_WALK(
         TheringssmppluginMod.Ring.CRYO,
         2,
         "Ice Walk",
         20000L,
         "Frozone-style: for 30s ice forms under your feet wherever you go, on the ground, over water and in mid-air. Jump to climb the ice you make, double-tap jump to fly, and hold sneak to melt the ice under you and drop down"
      ),
      ICE_AGE(
         TheringssmppluginMod.Ring.CRYO,
         3,
         "Ice Age (Ultimate)",
         60000L,
         "Turns the 20 block radius around you into a howling snow storm for 45s (the ground turns to snow and water freezes over): enemies inside get Slowness II, Mining Fatigue I and Freezing. Ice spikes keep erupting inside the area (5 hearts the first time one catches you, 3 hearts plus Slowness II and Mining Fatigue II after that)"
      ),
      TIME_PRISON(
         TheringssmppluginMod.Ring.TIME,
         1,
         "Timeout",
         10000L,
         "The clock on the ground becomes a Wipeout-style spinning hazard for 30s: a giant arm sweeps the 10 block zone and speeds up as it goes. Players inside can't move at all except to jump (so jump over the arm!) and get random gravity. You can't move while it is active"
      ),
      TIME_STASIS(TheringssmppluginMod.Ring.TIME, 2, "Time Warp", 10000L, "Gain Speed III and Haste II for 30s"),
      THE_WORLD(
         TheringssmppluginMod.Ring.TIME,
         3,
         "The World (Ultimate)",
         10000L,
         "Time stops within 9 chunks for 6s. Everything is frozen but you, and you gain Speed III and Haste II. All damage you deal lands afterwards and totems still work. Teammates freeze too"
      ),
      NATURES_TOUCH(
         TheringssmppluginMod.Ring.HARMONY,
         1,
         "Nature's Touch",
         10000L,
         "Drain the land within 5 blocks to heal yourself a little (up to 4 hearts). You and trusted teammates within 10 blocks get Absorption II and Regeneration I, and every armor piece mends by 16. The dead land slows anyone walking on it for 30s"
      ),
      WILT(
         TheringssmppluginMod.Ring.HARMONY,
         2,
         "Wilt",
         10000L,
         "Steal 2 hearts from the enemy you look at (you heal them). For 20s the enemy is marked: the first time you hit them with a ring ability their max health is locked 2 hearts lower until the mark ends"
      ),
      RING_OF_LIFE(
         TheringssmppluginMod.Ring.HARMONY,
         3,
         "Ring of Life (Ultimate)",
         30000L,
         "For 25s, trusted teammates within 10 blocks get Regeneration III and are revived the first time they would die, keeping their loot. Ends if you die"
      ),
      WHIRLPOOL(
         TheringssmppluginMod.Ring.TIDE,
         1,
         "Whirlpool",
         10000L,
         "Drag enemies within 5 blocks around you in a whirlpool for 6s. 0.5 heart every half second (6 hearts total). Enemies caught in it can't attack you"
      ),
      BUBBLE_SHIELD(
         TheringssmppluginMod.Ring.TIDE,
         2,
         "Bubble Shield",
         10000L,
         "Wrap yourself in a water bubble for 8s. It soaks every hit and pops after 7 hits, or 5 full hits (3+ hearts each)"
      ),
      TSUNAMI(
         TheringssmppluginMod.Ring.TIDE,
         3,
         "Tsunami (Ultimate)",
         60000L,
         "A huge hollow wave of real water 11 blocks wide and 8 high (it travels about 15 blocks, 20 while surfing) rises out of the ground, curls over at the top and surges forward, drags everything in its path along for 6 hearts, then slowly sinks back down and dries up (the world goes back to normal). It lasts 1 second longer for every level of the Tide Ring. Turn on /tsunamisurftoggle to ride the top of it on a surfboard: steer left and right, jump to hop off"
      ),
      MINI_VOLCANO(
         TheringssmppluginMod.Ring.VOLCANIC,
         1,
         "Mini Volcano",
         10000L,
         "A small eruption lasts 10s and keeps boiling all water within 10 blocks away to pure air, like the Nether"
      ),
      FIRE_SHOT(TheringssmppluginMod.Ring.VOLCANIC, 2, "Fire Shot", 10000L, "Fire 4 small fire rocks. Each sets the enemy on fire and does 1 heart"),
      METEOR_FALL(
         TheringssmppluginMod.Ring.VOLCANIC,
         3,
         "Meteor Fall (Ultimate)",
         10000L,
         "Meteors of all sizes rain from the sky for 15s, exploding the ground for 1 to 6 hearts each depending on the meteor"
      ),
      GUST(
         TheringssmppluginMod.Ring.CYCLONE,
         1,
         "Gust",
         10000L,
         "Blast wind around you. Enemies within 7 blocks are thrown high into the air, then slammed down for 3 hearts"
      ),
      WIND_DASH(
         TheringssmppluginMod.Ring.CYCLONE,
         2,
         "Wind Dash",
         10000L,
         "Dash forward through the air, tearing through cobwebs and piercing every enemy in your path for 4 hearts"
      ),
      TORNADO(
         TheringssmppluginMod.Ring.CYCLONE,
         3,
         "Tornado (Ultimate)",
         10000L,
         "Summon a tornado of flying debris that rolls forward about 15 blocks in a straight line over 8s. It sucks enemies in, lifts them up and keeps hold of them for up to 3.5s (or until it fades), pelting them with debris (6 hearts max each). Anyone who gets out stays out unless they walk back in"
      ),
      CURSE(
         TheringssmppluginMod.Ring.HEX,
         1,
         "Curse",
         10000L,
         "Cast a curse on the enemy you look at: damage only, 3 ticks totalling 1.5 hearts and no status effects. Punch a cursed enemy to light up the locator bar on them for 30 minutes"
      ),
      HAUNT(
         TheringssmppluginMod.Ring.HEX, 2, "Haunt", 10000L, "Slip into the spirit realm and drift around within 10 blocks. Sneak (or wait 10s) to pop back out"
      ),
      SPIRIT_REALM(
         TheringssmppluginMod.Ring.HEX,
         3,
         "Domain Expansion: Spirit Realm (Ultimate)",
         120000L,
         "Every mob you kill can be stored (up to 3). The ultimate releases your stored mobs for 20s to attack other players, then they return into you to be used again. Mobs that aren't undead have a chance to turn on you instead. Use /spiritmobs to see and drop the mobs you have stored"
      ),
      HEAVY_LIFT(
         TheringssmppluginMod.Ring.TITAN,
         1,
         "Heavy Lift",
         10000L,
         "Lift the enemy you look at for 3s, stunning them (they can only eat a golden apple), then throw them. They get Slowness II and Weakness I for 30s"
      ),
      PROTEIN_SHAKE(
         TheringssmppluginMod.Ring.TITAN,
         2,
         "Titan Punch",
         10000L,
         "Wind up and smash the enemy you look at (within 5 blocks) with a Titan-sized punch: 5 hearts of damage and a huge knockback."
      ),
      BONE_CRUSHER(
         TheringssmppluginMod.Ring.TITAN,
         3,
         "Bone Crusher (Ultimate)",
         10000L,
         "For 60s every axe crit applies Slowness and Weakness, stacking up to III on both. Ten crits on one enemy stun them for 5s"
      ),
      QUICK_HANDS(TheringssmppluginMod.Ring.SURGE, 1, "Quick Hands", 10000L, "Gain Haste II for 30s"),
      FLASH_STEP(
         TheringssmppluginMod.Ring.SURGE,
         2,
         "Flash Step",
         10000L,
         "Teleport behind the enemy you look at after a 1s delay (an indicator shows where) and strike them with lightning for 2 hearts. Two charges, each recharging in 10s"
      ),
      IM_FASTER(
         TheringssmppluginMod.Ring.SURGE,
         3,
         "I'm Faster (Ultimate)",
         10000L,
         "For 90s everyone else in your chunk gets Slowness II and Mining Fatigue, and a thunder storm rolls in: every 15s each of them has a 30% chance to be struck for 3 hearts"
      ),
      EXP_THROW(TheringssmppluginMod.Ring.FORTUNE, 1, "EXP Throw", 5000L, "Spend 1 level of experience to hurl it at the enemy you look at for 3 hearts"),
      DUMB_WAYS(
         TheringssmppluginMod.Ring.FORTUNE,
         2,
         "Fortune V",
         120000L,
         "Gain Fortune V for 60s: every ore and crop you break drops as if mined with Fortune V (diamonds, emeralds, coal, copper, iron, gold, lapis, redstone, quartz and more, up to 6x). Silk Touch is not affected."
      ),
      GAMBLING_RUSH(
         TheringssmppluginMod.Ring.FORTUNE,
         3,
         "Gambling Rush (Ultimate)",
         10000L,
         "Everyone within 12 blocks, you included, spins the slot machine. 777 is safe, otherwise they take 6 hearts minus 2 for every Fortune Ring they hit. You always hit 777: Speed III 45s, Regeneration V 10s, Resistance II 30s"
      ),
      EXIT_DOOR(
         TheringssmppluginMod.Ring.POMNI,
         1,
         "Exit Door",
         10000L,
         "Cast once to place the Exit (a red door, it stays until you place the Entrance), cast again to place the Entrance. The Exit stays until the Entrance's 5s timer ends, then both doors vanish together. For those 5s anything that walks into either door comes out of the other, so people can follow you before the doors slam shut"
      ),
      MAPLE_SYRUP(
         TheringssmppluginMod.Ring.POMNI,
         2,
         "Maple Syrup Splat",
         10000L,
         "Throw a bottle of maple syrup that splats into a sticky puddle for 6s. Enemies in it are slowed to a crawl and can't jump. You and your trusted teammates move normally"
      ),
      ABSTRACTION(
         TheringssmppluginMod.Ring.POMNI,
         3,
         "Abstraction (Ultimate)",
         60000L,
         "Become the Abstracted for 20s: you deal much more damage and take less, a dark glitching overlay covers the edges of your screen, and your inventory is locked away so you can only use monster abilities (Pounce, Screech, Glitch Step). Everything comes back when it ends"
      ),
      PSYCHIC_GRASP(
         TheringssmppluginMod.Ring.PSYCHIC,
         1,
         "Psychic Grasp",
         1000L,
         "Lock onto the enemy under your crosshair and seize telekinetic control: they are lifted, frozen in place (no moving, attacking or abilities) and carried wherever you look. Hold up to 5 (5 stamina to grab, 3 stamina/s each). Cast with no new enemy in sight to throw them all for heavy impact damage (15 stamina)."
      ),
      GRAVITATIONAL_ANNIHILATION(
         TheringssmppluginMod.Ring.PSYCHIC,
         2,
         "Gravitational Annihilation",
         30000L,
         "Open an enormous gravity sphere where you aim (20 stamina). Everything inside is pulled to its centre and suspended; steer the sphere with your gaze. After 5 seconds it collapses in a gravitational explosion: heavy damage and powerful knockback."
      ),
      GOD_COMPLEX(
         TheringssmppluginMod.Ring.PSYCHIC,
         3,
         "GOD COMPLEX",
         150000L,
         "For 30 seconds you rule gravity: nearby enemies are lifted automatically (up to 5), enemy movement abilities are crushed, Psychic Grasp costs no stamina, stamina regenerates twice as fast, you are immune to knockback and incoming projectiles hang in orbit around you. Cast again, or let it end, to unleash DIVINE JUDGMENT: every suspended enemy is gathered above you and crushed in a devastating psychic shockwave."
      ),
      SHADOWSTEP(
         TheringssmppluginMod.Ring.SHADOW,
         1,
         "Shadowstep",
         12000L,
         "Teleport behind the enemy you look at (20 blocks), or blink 10 blocks forward. Brief invisibility and speed."
      ),
      VEIL_OF_NIGHT(
         TheringssmppluginMod.Ring.SHADOW,
         2,
         "Veil of Night",
         30000L,
         "Blind and slow enemies within 8 blocks while you turn invisible and fast for 5 seconds."
      ),
      ECLIPSE(
         TheringssmppluginMod.Ring.SHADOW,
         3,
         "ECLIPSE",
         150000L,
         "30 seconds: enemies within 20 blocks suffer Darkness and Slowness, you are invisible and fast, and backstabs deal double damage."
      ),
      VENOM_SPIT(TheringssmppluginMod.Ring.VENOM, 1, "Venom Spit", 8000L, "Spit venom at the enemy you look at (25 blocks): 2 hearts, Poison III and slowness."),
      TOXIC_CLOUD(
         TheringssmppluginMod.Ring.VENOM, 2, "Toxic Cloud", 25000L, "Leave a toxic cloud ahead of you for 5 seconds: enemies inside are poisoned and weakened."
      ),
      PLAGUE(
         TheringssmppluginMod.Ring.VENOM,
         3,
         "PLAGUE",
         150000L,
         "30 seconds: enemies within 15 blocks are poisoned and withered while you are fast and regenerate."
      ),
      BLOOD_PACT(
         TheringssmppluginMod.Ring.BLOOD,
         1,
         "Blood Pact",
         20000L,
         "Sacrifice 3 hearts for Strength II and Speed II for 10 seconds (you need more than 4 hearts)."
      ),
      CRIMSON_LASH(
         TheringssmppluginMod.Ring.BLOOD, 2, "Crimson Lash", 12000L, "Lash the enemy you look at (12 blocks): 5 hearts of damage, and you heal 3 hearts."
      ),
      BLOODMOON(
         TheringssmppluginMod.Ring.BLOOD,
         3,
         "BLOODMOON",
         150000L,
         "30 seconds: you heal half of the damage you deal, with Strength II and Resistance I, and nearby enemies glow."
      ),
      SHARD_BARRIER(TheringssmppluginMod.Ring.CRYSTAL, 1, "Shard Barrier", 20000L, "5 seconds: incoming damage is cut by 60 percent."),
      PRISM_BURST(
         TheringssmppluginMod.Ring.CRYSTAL,
         2,
         "Prism Burst",
         18000L,
         "Shards explode outward: enemies within 7 blocks take 3 hearts, are knocked back and slowed, and you gain Absorption II."
      ),
      DIAMOND_FORTRESS(
         TheringssmppluginMod.Ring.CRYSTAL,
         3,
         "DIAMOND FORTRESS",
         150000L,
         "30 seconds: Resistance III, Absorption IV, 70 percent less damage, half of melee damage reflected and a thorn aura. You are slowed."
      ),
      RADIANT_FLASH(
         TheringssmppluginMod.Ring.SOLAR, 1, "Radiant Flash", 15000L, "Blind and highlight enemies within 10 blocks while you gain Speed II for 3 seconds."
      ),
      HEALING_LIGHT(TheringssmppluginMod.Ring.SOLAR, 2, "Healing Light", 18000L, "Heal 5 hearts and gain Regeneration II."),
      SOLAR_ZENITH(
         TheringssmppluginMod.Ring.SOLAR,
         3,
         "SOLAR ZENITH",
         150000L,
         "30 seconds: Regeneration II, Speed II and Strength while enemies within 12 blocks burn with radiant damage and glow. Ends in a Supernova."
      );
      final TheringssmppluginMod.Ring ring;
      final int slot;
      final String displayName;
      final long cooldownMs;
      final String description;

      private Ability(TheringssmppluginMod.Ring ring, int slot, String displayName, long cooldownMs, String description) {
         this.ring = ring;
         this.slot = slot;
         this.displayName = displayName;
         this.cooldownMs = cooldownMs;
         this.description = description;
      }
   }

   static final class AbilitySettings {
      boolean enabled = true;
      long cooldownMs = -1L;
      double damage = -1.0;
      double duration = 1.0;
   }

   static final class Abstraction {
      final long[] readyAt = new long[3];
      BukkitTask task;
   }

   static final class BoneCrusher {
      final long until;
      final Map<UUID, Integer> crits = new HashMap<>();

      BoneCrusher(long until) {
         this.until = until;
      }
   }

   static final class DoorSet {
      final Location base;
      final List<Entity> parts = new ArrayList<>();

      DoorSet(Location base) {
         this.base = base;
      }
   }

   record DrainedBlock(Block block, BlockData original, Material expected) {
   }

   record FeatureToggle(String label, Material icon, String line1, String line2, BooleanSupplier get, Consumer<Boolean> set) {
   }

   static final class FlashCharges {
      int charges = 2;
      long nextAt = 0L;
   }

   static final class FnCommand extends Command {
      private final BiPredicate<CommandSender, String[]> fn;
      private final BiFunction<CommandSender, String[], List<String>> completer;
      private Predicate<CommandSender> visibleTo = null;
      private String needs = "Everyone";

      TheringssmppluginMod.FnCommand needs(String who) {
         this.needs = who;
         return this;
      }

      String needsText() {
         return this.needs;
      }

      TheringssmppluginMod.FnCommand visibleWhen(Predicate<CommandSender> rule) {
         this.visibleTo = rule;
         return this;
      }

      public boolean testPermissionSilent(CommandSender target) {
         return !TheringssmppluginMod.DISABLED_COMMANDS.contains(this.getName())
               || TheringssmppluginMod.adminCheck != null && TheringssmppluginMod.adminCheck.test(target)
            ? this.visibleTo == null || this.visibleTo.test(target)
            : false;
      }

      FnCommand(
         String name,
         String description,
         String usage,
         List<String> aliases,
         BiPredicate<CommandSender, String[]> fn,
         BiFunction<CommandSender, String[], List<String>> completer
      ) {
         super(name, description, usage, aliases);
         this.fn = fn;
         this.completer = completer;
      }

      public boolean execute(CommandSender sender, String label, String[] args) {
         return this.fn.test(sender, args);
      }

      public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
         return this.completer.apply(sender, args);
      }
   }

   record FrostSpec(String model, Axis axis) {
   }

   static final class Frozen {
      final LivingEntity entity;
      final Location anchor;
      final boolean hadAI;
      final boolean hadGravity;
      final Color color;
      final boolean ice;
      long until;

      Frozen(LivingEntity entity, Location anchor, boolean hadAI, boolean hadGravity, long until, Color color, boolean ice) {
         this.entity = entity;
         this.anchor = anchor;
         this.hadAI = hadAI;
         this.hadGravity = hadGravity;
         this.until = until;
         this.color = color;
         this.ice = ice;
      }
   }

   static final class FxPiece {
      BlockDisplay d;
      Vector v;
      Location p;
      float size;
      Vector3f axis;
      float angle;
      float spin;
   }

   static final class Haunt {
      final Location origin;
      final GameMode previous;
      final long startedAt = System.currentTimeMillis();
      BukkitTask task;

      Haunt(Location origin, GameMode previous) {
         this.origin = origin;
         this.previous = previous;
      }
   }

   static final class HexMobMenu implements InventoryHolder {
      EntityType pending;
      boolean resolved;
      Inventory inventory;

      public Inventory getInventory() {
         return this.inventory;
      }
   }

   static enum MenuView {
      PLAYERS,
      PLAYER,
      ACTION,
      RINGS,
      EXTRAS,
      ITEMS,
      TOOLS,
      SETTINGS,
      SET_RING,
      SET_ABILITY,
      COMMANDS,
      RECIPES;
   }

   record MeteorType(
      Material core,
      float coreSize,
      Material[] chunks,
      int chunkCount,
      float chunkMin,
      float chunkMax,
      double damage,
      double radius,
      int steps,
      int fireTicks,
      int weight,
      boolean cluster
   ) {
   }

   static final class ModMenu implements InventoryHolder {
      TheringssmppluginMod.MenuView view = TheringssmppluginMod.MenuView.PLAYERS;
      UUID target;
      int page;
      int ringSlot = -1;
      boolean swapping;
      TheringssmppluginMod.Ring setRing;
      TheringssmppluginMod.Ability setAbility;
      boolean rightClick;
      int giveLevel;
      Inventory inventory;

      public Inventory getInventory() {
         return this.inventory;
      }
   }

   static enum Mode {
      COMMANDS,
      CLICK;
   }

   record MoveParam(String key, String label, double def, double step, double min, double max) {
   }

   record Paused(Entity entity, Vector velocity, boolean gravity, int fuse) {
   }

   static final class Realm {
      final Location center;
      final Set<UUID> trapped = new HashSet<>();
      final List<BlockDisplay> displays = new ArrayList<>();
      long endsAt = Long.MAX_VALUE;

      Realm(Location center) {
         this.center = center;
      }
   }

   static final class RecipeDef {
      final String id;
      final String title;
      final Material icon;
      boolean enabled = false;
      int amount = 1;
      String[] grid = new String[]{"", "", "", "", "", "", "", "", ""};

      RecipeDef(String id, String title, Material icon) {
         this.id = id;
         this.title = title;
         this.icon = icon;
      }
   }

   static final class RecipeEditor implements InventoryHolder {
      TheringssmppluginMod.RecipeDef def;
      boolean enabled;
      int amount;
      Inventory inventory;

      public Inventory getInventory() {
         return this.inventory;
      }
   }

   static enum Ring {
      CRYO(
         "cryo",
         "Cryo Ring",
         NamedTextColor.BLUE,
         Color.fromRGB(120, 200, 255),
         "5% chance for melee hits to give enemies the Freezing effect for 4s (5s cooldown)",
         "Type /frost for Frost Walker for 30s: water freezes under your feet (10s cooldown)",
         "A little faster on snow and ice",
         "Slowness is less effective and you are immune to powder snow freezing"
      ),
      HARMONY(
         "harmony",
         "Harmony Ring",
         NamedTextColor.GREEN,
         Color.fromRGB(90, 230, 120),
         "Permanent Regeneration I and Speed I",
         "All food gives 1.5x saturation (golden apples give Absorption I)",
         "Land 3 hits in a row to start lifestealing",
         "Immune to Poison and Wither",
         "Double damage to undead mobs",
         "Planted crops grow instantly"
      ),
      HEX(
         "hex",
         "Hex Ring",
         NamedTextColor.DARK_PURPLE,
         Color.fromRGB(160, 50, 220),
         "Undead mobs don't attack you",
         "10% chance to phase through attacks (you don't get hit, 3s cooldown)",
         "5% chance for melee hits to give a random potion effect: Darkness/Blindness, Wither, Poison, Weakness or Slowness (5s cooldown)"
      ),
      TIDE(
         "tide",
         "Tide Ring",
         NamedTextColor.DARK_AQUA,
         Color.fromRGB(40, 170, 190),
         "Dolphin's Grace: swim faster in water",
         "Tridents swing like swords and fly faster when thrown",
         "Drowned and Guardians (Elder too) leave you alone",
         "Permanent Water Breathing"
      ),
      TIME(
         "time",
         "Time Ring",
         NamedTextColor.LIGHT_PURPLE,
         Color.fromRGB(200, 160, 255),
         "Haste II while mining blocks",
         "5% chance for melee hits to inflict Mining Fatigue or Slowness for 1-3s (5s cooldown)",
         "Furnaces and brewing stands you use work instantly",
         "Immune to Mining Fatigue and Slowness"
      ),
      VOLCANIC(
         "volcanic",
         "Volcanic Ring",
         NamedTextColor.GOLD,
         Color.fromRGB(255, 130, 20),
         "Permanent Fire Resistance",
         "5% chance for melee hits to set enemies on fire (5s cooldown)",
         "Furnaces, blast furnaces and smokers you use cook instantly",
         "Piglins, Piglin Brutes and Hoglins leave you alone"
      ),
      CYCLONE(
         "cyclone",
         "Cyclone Ring",
         NamedTextColor.WHITE,
         Color.fromRGB(235, 235, 235),
         "Double jump: tap jump twice in the air for a powerful boost that launches you far (10s cooldown)",
         "No fall damage",
         "Wind charges boost you a little more",
         "Fleet foot: Skulk can't hear you",
         "Jumping never tramples crops",
         "Type /ely to summon elytra for 8s (10s cooldown)"
      ),
      FORTUNE(
         "fortune",
         "Fortune Ring",
         NamedTextColor.YELLOW,
         Color.fromRGB(230, 200, 40),
         "Hero of the Village III",
         "Luck V",
         "5% chance to double ore drops (2s cooldown)",
         "Gain 1.5x experience from every orb",
         "Double Netherite: ancient debris is smelted when mined and drops 2 netherite scrap",
         "Lucky Pouch: sneak and press the swap-hands key to open a pouch with 9 extra inventory slots"
      ),
      SURGE(
         "surge",
         "Surge Ring",
         NamedTextColor.AQUA,
         Color.fromRGB(30, 220, 230),
         "Permanent Speed I (Speed II while sprinting)",
         "5% chance to summon lightning when you hit something: 2 hearts (5s cooldown)",
         "Mounts you ride are faster",
         "Land 3 hits in a row for Haste I (Haste II from 6 hits)"
      ),
      TITAN(
         "titan",
         "Titan Ring",
         NamedTextColor.RED,
         Color.fromRGB(220, 20, 30),
         "Permanent Strength I (Strength II below 30% health)",
         "The lower your health, the more damage you deal (up to +40%)",
         "Blood tracker: wounded players bleed for you. Sneak to see the closest one's distance and direction",
         "A crit chain of 3+ deals 1.2x damage (1.3x from 5)"
      ),
      VERDANT(
         "verdant",
         "Verdant Ring",
         NamedTextColor.DARK_GREEN,
         Color.fromRGB(40, 190, 50),
         "5% chance for your melee hits to poison enemies for 2s (5s cooldown)",
         "Crouch to grow tall grass around you (10s cooldown)",
         "Photosynthesis: slowly mends your armor in the sun (1 durability per second)"
      ),
      POMNI("pomni", "Pomni Ring", NamedTextColor.RED, Color.fromRGB(190, 50, 70)),
      PSYCHIC(
         "psychic",
         "Psychic Ring",
         NamedTextColor.LIGHT_PURPLE,
         Color.fromRGB(200, 90, 255),
         "Levitation: you hover slightly above the ground without needing to jump. Toggle it with /levitation.",
         "Psychic Awareness: you sense nearby players through walls.",
         "Psychic Stability: you cannot be stunned, slowed, blinded or disoriented.",
         "Weightless: you take no fall damage and drift down gently when airborne."
      ),
      SHADOW(
         "shadow",
         "Shadow Ring",
         NamedTextColor.DARK_GRAY,
         Color.fromRGB(90, 60, 140),
         "Nightstalker: permanent night vision.",
         "Light Footed: sneaking makes you faster.",
         "Backstab: hits from behind deal 40 percent more damage.",
         "Dark Sense: you take 15 percent less damage in the dark."
      ),
      VENOM(
         "venom",
         "Venom Ring",
         NamedTextColor.DARK_GREEN,
         Color.fromRGB(120, 210, 40),
         "Antivenom: poison cannot hurt you, it heals you instead.",
         "Toxic Touch: your melee hits poison enemies.",
         "Venomous Blood: attackers have a 25 percent chance to be poisoned.",
         "Predator's Pace: you are faster while a poisoned enemy is near."
      ),
      BLOOD(
         "blood",
         "Blood Ring",
         NamedTextColor.DARK_RED,
         Color.fromRGB(170, 10, 30),
         "Lifesteal: heal 15 percent of the damage you deal.",
         "Bloodlust: kills give Strength and 2 hearts.",
         "Crimson Resolve: you take 10 percent less damage below half health.",
         "Frenzy: you are faster below half health."
      ),
      CRYSTAL(
         "crystal",
         "Crystal Ring",
         NamedTextColor.BLUE,
         Color.fromRGB(110, 130, 255),
         "Crystalline Skin: permanent Resistance I.",
         "Prism Guard: projectiles deal 30 percent less damage.",
         "Reflective Shards: 20 percent chance to reflect 30 percent of melee damage.",
         "Prospector's Eye: permanent Haste I."
      ),
      SOLAR(
         "solar",
         "Solar Ring",
         NamedTextColor.GOLD,
         Color.fromRGB(255, 200, 50),
         "Sun-kissed: regeneration in daylight under open sky.",
         "Dawn Stride: speed in daylight under open sky.",
         "Purify: poison, wither, blindness, nausea and darkness are cleared.",
         "Undead Bane: you deal 30 percent more damage to undead."
      );
      final String id;
      final String displayName;
      final NamedTextColor color;
      final Color dust;
      final List<String> passives;

      private Ring(String id, String displayName, NamedTextColor color, Color dust, String... passives) {
         this.id = id;
         this.displayName = displayName;
         this.color = color;
         this.dust = dust;
         this.passives = List.of(passives);
      }

      static TheringssmppluginMod.Ring fromId(String id) {
         for (TheringssmppluginMod.Ring ring : values()) {
            if (ring.id.equalsIgnoreCase(id)) {
               return ring;
            }
         }

         return null;
      }
   }

   record Sample(Location loc, double health) {
   }

   static final class SightGlow {
      int count;
      boolean wasGlowing;
      String name;
      String previousTeam;
   }

   record SnowEdit(BlockData original, Material placed, boolean visual, BlockData shown) {
      SnowEdit(BlockData original, Material placed) {
         this(original, placed, false, null);
      }
   }

   record Stasis(Location loc, ItemStack[] storage, ItemStack[] armor, ItemStack offhand) {
   }

   static final class SurfRide {
      final List<Display> parts = new ArrayList<>();
      final Vector fwd;
      boolean active = true;
      double latVel;
      double ySmooth;
      boolean ySet;
      double yaw0;
      boolean yawSet;
      double path;
      double lastDx;
      double lastDz;
      boolean pathSet;

      SurfRide(Vector fwd) {
         this.fwd = fwd.clone();
      }
   }

   static final class TimeStopState {
      final UUID caster;
      final Set<UUID> frozenIds = new HashSet<>();
      final List<TheringssmppluginMod.Paused> paused = new ArrayList<>();
      final Map<UUID, Double> pending = new HashMap<>();

      TimeStopState(UUID caster) {
         this.caster = caster;
      }
   }

   static final class VoidGenerator extends ChunkGenerator {
      public boolean shouldGenerateNoise() {
         return false;
      }

      public boolean shouldGenerateSurface() {
         return false;
      }

      public boolean shouldGenerateCaves() {
         return false;
      }

      public boolean shouldGenerateDecorations() {
         return false;
      }

      public boolean shouldGenerateMobs() {
         return false;
      }

      public boolean shouldGenerateStructures() {
         return false;
      }

      public Location getFixedSpawnLocation(World world, Random random) {
         return new Location(world, 0.5, 65.0, 3.5);
      }
   }
}
