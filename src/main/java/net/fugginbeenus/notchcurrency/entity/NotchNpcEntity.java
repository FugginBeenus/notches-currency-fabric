package net.fugginbeenus.notchcurrency.entity;

import net.fugginbeenus.notchcurrency.economy.npc.NpcRole;
import net.fugginbeenus.notchcurrency.npc.NotchNpcManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
// Only the types this class actually names in a signature. The utility calls live in compat/Geo;
// these cannot, because they appear in an implements clause and in override signatures.
// GeckoLib moves these at every major version. 5.x (MC 1.21.5 and up) put AnimatableManager under
// animatable.manager and PlayState under animation.object, and replaced AnimationState with
// AnimationTest. Only the names moved; the calls below are the same on both.
//? if >=1.21.5 {
/*import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.state.AnimationTest;
import software.bernie.geckolib.animation.object.PlayState;
*///?} elif >=1.21 {
/*import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
*///?} else {
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
//?}

import java.util.UUID;

public class NotchNpcEntity extends PathfinderMob implements GeoEntity {

    public enum OwnerType { PLAYER, SERVER }
    public enum Behavior { STATIONARY, WANDER, FOLLOW_OWNER, PATROL, GUARD }
    public enum DialogueMode { WINDOW, CHAT }

    private static final String IDLE_ANIM = "animation.notch_npc.idle";
    private static final String WALK_ANIM = "animation.notch_npc.walk";
    private static final String[] SPECIAL_ANIMS = {
            "animation.notch_npc.special_idle1",
            "animation.notch_npc.special_idle2",
            "animation.notch_npc.special_idle3",
    };
    private static final int[] SPECIAL_TICKS = {215, 341, 234};
    private static final int FLOURISH_EVERY = 600;
    private static final int BUNDLE_SPECIAL_TICKS = 200;
    private static final int APPLY_BATTERIES_PCT = 6;
    private static final int APPLY_DOZE_PCT = 10;
    private static final int APPLY_FLOURISH_PCT = 50;
    private static final double APPLY_ALONE_RANGE = 8.0;
    private final AnimatableInstanceCache geoCache = net.fugginbeenus.notchcurrency.compat.Geo.cache(this);
    public static final String MODEL_HUMANOID = "humanoid";
    public static final String MODEL_APPLY = "apply";
    public static final String SKIN_PRESET = "preset";
    public static final String SKIN_PLAYER = "player";
    public static final String SKIN_URL = "url";
    public static final String SKIN_VARIANT = "variant";

    private static final EntityDataAccessor<String> MODEL =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SKIN_TYPE =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SKIN_VALUE =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> SLIM =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TALK_BUBBLE =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SETTLED =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SCALE =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SCALE_Y =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SCALE_Z =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> TINT =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ALPHA =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HITBOX_W =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HITBOX_H =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> BOSS_BAR =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> BODY_OFFSET =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> NAME_OFFSET =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> BILLBOARD =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SUBTITLE =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> NPC_POSE =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.INT);

    public static final int POSE_STANDING = 0;
    public static final int POSE_SITTING = 1;
    public static final int POSE_SNEAKING = 2;
    public static final int POSE_SLEEPING = 3;
    public static final int POSE_CHILLING = 4;
    public static final int POSE_PRONE = 5;
    public static final int POSE_WAVING = 6;
    public static final int POSE_CUSTOM = 7;

    private static final EntityDataAccessor<String> PARTICLE_FX =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    NotchNpcEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> NAME_PLATE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    NotchNpcEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> KEYFRAME_TIMED =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    NotchNpcEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> KEYFRAME_TIMED_EVERY =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    NotchNpcEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> KEYFRAME_TIMED_RANDOM =
            net.minecraft.network.syncher.SynchedEntityData.defineId(
                    NotchNpcEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> KEYFRAME_IDLE =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> KEYFRAME_PLAY =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> KEYFRAME_START =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<CompoundTag> CUSTOM_POSE =
            SynchedEntityData.defineId(NotchNpcEntity.class,
                    net.fugginbeenus.notchcurrency.compat.Sync.compound());

    private static final EntityDataAccessor<Integer> POSE_ANIM =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<String> CUSTOM_CLIP =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<Integer> ATTACK_PULSE =
            SynchedEntityData.defineId(NotchNpcEntity.class, EntityDataSerializers.INT);

    public float clientSwingStartAge = -1000f;
    private int lastSeenAttackPulse = -1;

    public static final int ANIM_STATUE = 0;
    public static final int ANIM_BREATHE = 1;
    public static final int ANIM_LIVELY = 2;
    public static final int ANIM_COUNT = 3;

    @Nullable private float[] customPoseCache = null;

    private NpcRole role = NpcRole.NONE;
    @Nullable private UUID roleTarget = null;
    private OwnerType ownerType = OwnerType.PLAYER;
    @Nullable private UUID owner = null;
    private String ownerName = "";

    private Behavior behavior = Behavior.STATIONARY;
    private int wanderRadius = 8;
    private float patrolSpeed = 0.9f;
    private int patrolWaitTicks = 0;
    @Nullable private net.minecraft.core.BlockPos homePos = null;
    private final java.util.List<net.minecraft.core.BlockPos> waypoints = new java.util.ArrayList<>();
    private final java.util.List<net.minecraft.world.entity.ai.goal.Goal> behaviorGoals = new java.util.ArrayList<>();
    private final java.util.List<net.minecraft.world.entity.ai.goal.Goal> behaviorTargetGoals = new java.util.ArrayList<>();

    private net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree dialogue =
            new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree();
    private DialogueMode dialogueMode = DialogueMode.WINDOW;
    private net.fugginbeenus.notchcurrency.npc.action.NpcActions actions =
            new net.fugginbeenus.notchcurrency.npc.action.NpcActions();
    private String farewellText = "";
    private String rawName = "";
    private int textGen = -1;
    private String requiredPermission = "";

    private boolean protectedNpc = true;
    private boolean opensDoors = false;
    private boolean leashable = false;
    private boolean pushable = false;
    private boolean hostileToPlayers = false;
    private boolean fightsBack = false;
    private boolean protectOwner = false;
    private boolean attackMonsters = false;
    private boolean fightRivalFactions = false;
    private String factionId = "";
    private boolean usesFactionBank;
    private long loanLimit = -1;
    private int loanDays = -1;
    private int loanInterest = -1;
    private boolean loanTermsByAdmin = false;
    private int actionSweepVersion = 0;
    private String voiceSound = "";
    private int voicePitch = 100;
    private String hurtSound = "";
    private String deathSound = "";
    private String stepSound = "";
    private String angrySound = "";
    private String ambientSound = "";
    private int ambientEvery = 0;
    private boolean ambientRandom = true;
    private int soundListMode = 0;
    private final int[] soundTurn = new int[6];
    private int ambientTimer = -1;
    private int timedTimer = -1;
    private net.fugginbeenus.notchcurrency.npc.particle.ParticleEffect fxCache;
    private String fxCacheName;
    private int flyCeiling = 0;

    private net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule schedule =
            new net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule();
    private int scheduleActive = -1;

    @Nullable private Behavior scheduleBehavior = null;
    private int poseBeforeSchedule = -1;
    @Nullable private net.minecraft.core.BlockPos scheduleHome = null;
    private int scheduleRadius = 8;
    private int regen = 0;
    @Nullable private net.minecraft.world.entity.ai.goal.Goal doorGoal = null;

    @Nullable private java.util.UUID talkingTo = null;
    private int talkingTicks = 0;

    @Nullable private java.util.Set<java.util.UUID> proximityInside = null;
    @Nullable private java.util.Map<java.util.UUID, Integer> proximityFired = null;
    @Nullable private int[] lastFiredAge = null;
    private static final int PROXIMITY_SCAN_TICKS = 10;
    private static final int PROXIMITY_RECHARGE_TICKS = 200;

    private String followPlayerName = "";
    private boolean avoidMonsters = false;
    private boolean watchPlayers = true;
    @Nullable private LookAtPlayerGoal lookGoal;

    public static final int VIS_ALWAYS = 0, VIS_DAY = 1, VIS_NIGHT = 2;
    private int visibility = VIS_ALWAYS;
    private boolean manualInvisible = false;

    private String customRoleId = "";

    public NotchNpcEntity(EntityType<? extends NotchNpcEntity> type, Level world) {
        super(type, world);
        this.setPersistenceRequired();
    }

    @Override
    //? if >=1.21 {
    /*protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MODEL, MODEL_HUMANOID);
        builder.define(SKIN_TYPE, SKIN_PRESET);
        builder.define(SKIN_VALUE, "1");
        builder.define(SLIM, false);
        builder.define(TALK_BUBBLE, false);
        builder.define(SETTLED, true);
        builder.define(SCALE, 1.0f);
        builder.define(SCALE_Y, 1.0f);
        builder.define(SCALE_Z, 1.0f);
        builder.define(NAME_OFFSET, 0.0f);
        builder.define(TINT, -1);
        builder.define(ALPHA, 1.0f);
        builder.define(HITBOX_W, 1.0f);
        builder.define(HITBOX_H, 1.0f);
        builder.define(BOSS_BAR, false);
        builder.define(BODY_OFFSET, 0.0f);
        builder.define(BILLBOARD, "");
        builder.define(SUBTITLE, "");
        builder.define(NPC_POSE, POSE_STANDING);
        builder.define(CUSTOM_POSE, new CompoundTag());
        builder.define(KEYFRAME_IDLE, "");
        builder.define(KEYFRAME_TIMED, "");
        builder.define(PARTICLE_FX, "");
        builder.define(NAME_PLATE, "");
        builder.define(KEYFRAME_TIMED_EVERY, 0);
        builder.define(KEYFRAME_TIMED_RANDOM, true);
        builder.define(KEYFRAME_PLAY, "");
        builder.define(KEYFRAME_START, 0);
        builder.define(POSE_ANIM, ANIM_BREATHE);
        builder.define(CUSTOM_CLIP, "");
        builder.define(ATTACK_PULSE, 0);
    }
    *///?} else {
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(MODEL, MODEL_HUMANOID);
        this.entityData.define(SKIN_TYPE, SKIN_PRESET);
        this.entityData.define(SKIN_VALUE, "1");
        this.entityData.define(SLIM, false);
        this.entityData.define(TALK_BUBBLE, false);
        this.entityData.define(SETTLED, true);
        this.entityData.define(SCALE, 1.0f);
        this.entityData.define(SCALE_Y, 1.0f);
        this.entityData.define(SCALE_Z, 1.0f);
        this.entityData.define(NAME_OFFSET, 0.0f);
        this.entityData.define(TINT, -1);
        this.entityData.define(ALPHA, 1.0f);
        this.entityData.define(HITBOX_W, 1.0f);
        this.entityData.define(HITBOX_H, 1.0f);
        this.entityData.define(BOSS_BAR, false);
        this.entityData.define(BODY_OFFSET, 0.0f);
        this.entityData.define(BILLBOARD, "");
        this.entityData.define(SUBTITLE, "");
        this.entityData.define(NPC_POSE, POSE_STANDING);
        this.entityData.define(CUSTOM_POSE, new CompoundTag());
        this.entityData.define(KEYFRAME_IDLE, "");
        this.entityData.define(KEYFRAME_TIMED, "");
        this.entityData.define(PARTICLE_FX, "");
        this.entityData.define(NAME_PLATE, "");
        this.entityData.define(KEYFRAME_TIMED_EVERY, 0);
        this.entityData.define(KEYFRAME_TIMED_RANDOM, true);
        this.entityData.define(KEYFRAME_PLAY, "");
        this.entityData.define(KEYFRAME_START, 0);
        this.entityData.define(POSE_ANIM, ANIM_BREATHE);
        this.entityData.define(CUSTOM_CLIP, "");
        this.entityData.define(ATTACK_PULSE, 0);
    }
    //?}
    //? if >=1.21.11 {
    /*@Override
    public boolean doHurtTarget(net.minecraft.server.level.ServerLevel level,
                                net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(level, target);
    *///?} else {
    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
    //?}
        if (hit && !this.level().isClientSide) {
            this.entityData.set(ATTACK_PULSE, this.entityData.get(ATTACK_PULSE) + 1);
            playAngrySound();
        }
        return hit;
    }

    public String getCustomClip() { return this.entityData.get(CUSTOM_CLIP); }
    public void setCustomClip(String clip) {
        this.entityData.set(CUSTOM_CLIP, clip == null ? "" : clip.strip());
    }

    public int getPoseAnim() { return this.entityData.get(POSE_ANIM); }
    public void setPoseAnim(int anim) {
        this.entityData.set(POSE_ANIM, Math.max(0, Math.min(ANIM_COUNT - 1, anim)));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (HITBOX_W.equals(data) || HITBOX_H.equals(data)) {
            this.refreshDimensions();
        }
        if (CUSTOM_POSE.equals(data)) {
            customPoseCache = unpackCustomPose(this.entityData.get(CUSTOM_POSE));
        }
        if (ATTACK_PULSE.equals(data)) {
            int pulse = this.entityData.get(ATTACK_PULSE);
            if (lastSeenAttackPulse >= 0 && pulse != lastSeenAttackPulse) {
                clientSwingStartAge = this.tickCount;
            }
            lastSeenAttackPulse = pulse;
        }
    }

    @Nullable
    private static float[] unpackCustomPose(CompoundTag nbt) {
        if (nbt == null || nbt.isEmpty()) return null;
        float[] out = new float[18];
        for (int part = 0; part < 6; part++) {
            int[] rot = net.fugginbeenus.notchcurrency.compat.Nbt.intArray(nbt, Integer.toString(part));
            if (rot.length == 3) {
                out[part * 3] = rot[0];
                out[part * 3 + 1] = rot[1];
                out[part * 3 + 2] = rot[2];
            }
        }
        return out;
    }

    @Nullable
    public float[] getCustomPoseAngles() {
        return customPoseCache;
    }

    public void setCustomPosePart(int part, int x, int y, int z) {
        CompoundTag pose = this.entityData.get(CUSTOM_POSE).copy();
        if (part < 0) {
            pose = new CompoundTag();
        } else if (part < 6) {
            pose.putIntArray(Integer.toString(part), new int[]{clampDeg(x), clampDeg(y), clampDeg(z)});
        }
        this.entityData.set(CUSTOM_POSE, pose);
        customPoseCache = unpackCustomPose(pose);
    }

    private static int clampDeg(int deg) {
        return Math.max(-180, Math.min(180, deg));
    }

    public int getNpcPose() { return this.entityData.get(NPC_POSE); }

    public void setNpcPose(int pose) {
        int clamped = Math.max(POSE_STANDING, Math.min(POSE_CUSTOM, pose));
        this.entityData.set(NPC_POSE, clamped);
        this.setPose(entityPoseFor(clamped));
    }

    private static net.minecraft.world.entity.Pose entityPoseFor(int npcPose) {
        return switch (npcPose) {
            case POSE_SNEAKING -> net.minecraft.world.entity.Pose.CROUCHING;
            case POSE_SLEEPING -> net.minecraft.world.entity.Pose.SLEEPING;
            case POSE_PRONE -> net.minecraft.world.entity.Pose.SWIMMING;
            default -> net.minecraft.world.entity.Pose.STANDING;
        };
    }

    //? if <1.21 {
    @Override
    public float getNameTagOffsetY() {
        float base = switch (getNpcPose()) {
            case POSE_SLEEPING, POSE_PRONE -> 0.5f;
            case POSE_SNEAKING -> 1.7f;
            case POSE_SITTING, POSE_CHILLING -> 1.35f;
            default -> 1.95f;
        };
        return base * getScaleY() + 0.4f;
    }
    //?}

    public String getModelId() { return this.entityData.get(MODEL); }
    public void setModelId(String id) { this.entityData.set(MODEL, (id == null || id.isEmpty()) ? MODEL_HUMANOID : id); }

    public String getSkinType() { return this.entityData.get(SKIN_TYPE); }
    public void setSkinType(String t) { this.entityData.set(SKIN_TYPE, (t == null || t.isEmpty()) ? SKIN_PRESET : t); }

    public String getSkinValue() { return this.entityData.get(SKIN_VALUE); }
    public void setSkinValue(String v) { this.entityData.set(SKIN_VALUE, v == null ? "" : v); }

    public boolean isSlim() { return this.entityData.get(SLIM); }
    public void setSlim(boolean slim) { this.entityData.set(SLIM, slim); }

    public boolean showsTalkBubble() { return this.entityData.get(TALK_BUBBLE); }
    public void setTalkBubble(boolean show) { this.entityData.set(TALK_BUBBLE, show); }

    private static float clampNpcScale(float s) { return Math.max(0.3f, Math.min(3.0f, s)); }

    public float npcScale() { return this.entityData.get(SCALE); }

    //? if <1.21.11 {
    @Override
    public float getScale() { return npcScale(); }
    //?}

    public void setScale(float scale) {
        float clamped = clampNpcScale(scale);
        this.entityData.set(SCALE, clamped);
        //? if >=1.21.11 {
        /*net.minecraft.world.entity.ai.attributes.AttributeInstance scaleAttr =
                this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
        if (scaleAttr != null) scaleAttr.setBaseValue(clamped);
        *///?}
    }

    public float getScaleY() { return this.entityData.get(SCALE_Y); }
    public void setScaleY(float scale) { this.entityData.set(SCALE_Y, clampNpcScale(scale)); }

    public int getTint() { return this.entityData.get(TINT); }
    public void setTint(int rgb) { this.entityData.set(TINT, rgb); }
    public boolean hasTint() { return getTint() != -1; }

    public float getAlpha() { return this.entityData.get(ALPHA); }
    public void setAlpha(float a) { this.entityData.set(ALPHA, Math.max(0.1f, Math.min(1.0f, a))); }

    public float getHitboxWidth() { return this.entityData.get(HITBOX_W); }
    public float getHitboxHeight() { return this.entityData.get(HITBOX_H); }

    public void setHitboxWidth(float w) {
        this.entityData.set(HITBOX_W, Math.max(0.25f, Math.min(4.0f, w)));
        this.refreshDimensions();
    }

    public void setHitboxHeight(float h) {
        this.entityData.set(HITBOX_H, Math.max(0.25f, Math.min(4.0f, h)));
        this.refreshDimensions();
    }

    //? if >=1.21 {
    /*@Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        return sizedHitbox(super.getDefaultDimensions(pose));
    }
    *///?} else {
    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        return sizedHitbox(super.getDimensions(pose));
    }
    //?}

    private net.minecraft.world.entity.EntityDimensions sizedHitbox(
            net.minecraft.world.entity.EntityDimensions base) {
        try {
            float w = getHitboxWidth();
            float h = getHitboxHeight();
            return (w == 1.0f && h == 1.0f) ? base : base.scale(w, h);
        } catch (Exception tooEarly) {
            return base;
        }
    }

    public String getIdleAnimation() { return this.entityData.get(KEYFRAME_IDLE); }
    public void setIdleAnimation(String name) {
        this.entityData.set(KEYFRAME_IDLE, name == null ? "" : name.trim());
    }

    public String getPlayingAnimation() { return this.entityData.get(KEYFRAME_PLAY); }
    public int getAnimationStart() { return this.entityData.get(KEYFRAME_START); }
    public int getNpcAge() { return this.tickCount; }

    public String getNamePlate() {
        return net.fugginbeenus.notchcurrency.shop.SignStyles.clean(this.entityData.get(NAME_PLATE),
                net.fugginbeenus.notchcurrency.shop.SignStyles.NPC_DEFAULT);
    }
    public void setNamePlate(String id) {
        this.entityData.set(NAME_PLATE, net.fugginbeenus.notchcurrency.shop.SignStyles.clean(id,
                net.fugginbeenus.notchcurrency.shop.SignStyles.NPC_DEFAULT));
    }

    public String getParticleFx() { return this.entityData.get(PARTICLE_FX); }
    public void setParticleFx(String name) {
        this.entityData.set(PARTICLE_FX, name == null ? "" : name.trim());
        this.fxCacheName = null;
    }

    public String getTimedAnimation() { return this.entityData.get(KEYFRAME_TIMED); }
    public void setTimedAnimation(String name) {
        this.entityData.set(KEYFRAME_TIMED, name == null ? "" : name.trim());
        this.timedTimer = -1;
    }

    public int getTimedEvery() { return this.entityData.get(KEYFRAME_TIMED_EVERY); }
    public void setTimedEvery(int seconds) {
        this.entityData.set(KEYFRAME_TIMED_EVERY, Math.max(0, Math.min(600, seconds)));
        this.timedTimer = -1;
    }

    public boolean isTimedRandom() { return this.entityData.get(KEYFRAME_TIMED_RANDOM); }
    public void setTimedRandom(boolean random) { this.entityData.set(KEYFRAME_TIMED_RANDOM, random); }

    public void playAnimationOnce(String name) {
        this.entityData.set(KEYFRAME_PLAY, name == null ? "" : name.trim());
        this.entityData.set(KEYFRAME_START, this.tickCount);
    }

    public boolean showsBossBar() { return this.entityData.get(BOSS_BAR); }
    public void setBossBar(boolean on) { this.entityData.set(BOSS_BAR, on); }

    public float getScaleZ() { return this.entityData.get(SCALE_Z); }
    public void setScaleZ(float scale) { this.entityData.set(SCALE_Z, clampNpcScale(scale)); }

    public static final int MAX_SUBTITLE_LENGTH = 32;

    public String getSubtitle() { return this.entityData.get(SUBTITLE); }

    public void setSubtitle(String text) {
        String out = text == null ? "" : text.replace('\n', ' ').trim();
        if (out.length() > MAX_SUBTITLE_LENGTH) out = out.substring(0, MAX_SUBTITLE_LENGTH);
        this.entityData.set(SUBTITLE, out);
    }

    public String getVoice() { return voiceSound; }

    public void setVoice(String soundId) {
        this.voiceSound = soundId == null ? "" : soundId;
    }

    public int getVoicePitchPercent() { return voicePitch; }

    public void setVoicePitchPercent(int percent) {
        this.voicePitch = Math.max(50, Math.min(200, percent));
    }

    public void playVoice() {
        playSlot(voiceSound, SLOT_VOICE, 1.0f);
    }

    public static final int MAX_SOUNDS = 8;
    public static final int SOUNDS_RANDOM = 0, SOUNDS_ALL = 1, SOUNDS_IN_ORDER = 2;
    private static final int SLOT_VOICE = 0, SLOT_AMBIENT = 1, SLOT_HURT = 2, SLOT_DEATH = 3,
            SLOT_STEP = 4, SLOT_ANGRY = 5;

    public static java.util.List<String> soundIds(String raw) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (raw == null) return out;
        for (String part : raw.split(",")) {
            String id = part.trim();
            if (!id.isEmpty()) out.add(id);
        }
        return out;
    }

    public int getSoundListMode() { return soundListMode; }

    public void setSoundListMode(int mode) {
        this.soundListMode = Math.max(SOUNDS_RANDOM, Math.min(SOUNDS_IN_ORDER, mode));
    }

    private java.util.List<net.minecraft.sounds.SoundEvent> pickSounds(String raw, int slot) {
        java.util.List<String> ids = soundIds(raw);
        java.util.List<net.minecraft.sounds.SoundEvent> out = new java.util.ArrayList<>();
        if (ids.isEmpty()) return out;
        java.util.List<String> chosen = switch (soundListMode) {
            case SOUNDS_ALL -> ids;
            case SOUNDS_IN_ORDER -> java.util.List.of(ids.get(Math.floorMod(soundTurn[slot]++, ids.size())));
            default -> java.util.List.of(ids.get(this.getRandom().nextInt(ids.size())));
        };
        for (String id : chosen) {
            net.minecraft.sounds.SoundEvent sound = soundById(id);
            if (sound != null) out.add(sound);
        }
        return out;
    }

    @Nullable
    private net.minecraft.sounds.SoundEvent firstPlayingRest(String raw, int slot) {
        java.util.List<net.minecraft.sounds.SoundEvent> picked = pickSounds(raw, slot);
        if (picked.isEmpty()) return null;
        for (int i = 1; i < picked.size(); i++) {
            this.playSound(picked.get(i), this.getSoundVolume(), this.getVoicePitch());
        }
        return picked.get(0);
    }

    @Nullable
    private net.minecraft.sounds.SoundEvent soundById(String soundId) {
        if (soundId == null || soundId.isEmpty()) return null;
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(soundId);
        if (id == null) return null;
        net.minecraft.sounds.SoundEvent known = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.get(id);
        return known != null ? known : net.minecraft.sounds.SoundEvent.createVariableRangeEvent(id);
    }

    private void playSlot(String raw, int slot, float volume) {
        if (this.isSilent()) return;
        for (net.minecraft.sounds.SoundEvent sound : pickSounds(raw, slot)) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound,
                    net.minecraft.sounds.SoundSource.NEUTRAL, volume, voicePitch / 100.0f);
        }
    }

    public String getHurtSoundId() { return hurtSound; }
    public void setHurtSoundId(String id) { this.hurtSound = id == null ? "" : id.trim(); }

    public String getDeathSoundId() { return deathSound; }
    public void setDeathSoundId(String id) { this.deathSound = id == null ? "" : id.trim(); }

    public String getStepSoundId() { return stepSound; }
    public void setStepSoundId(String id) { this.stepSound = id == null ? "" : id.trim(); }

    public String getAngrySoundId() { return angrySound; }
    public void setAngrySoundId(String id) { this.angrySound = id == null ? "" : id.trim(); }

    public String getAmbientSoundId() { return ambientSound; }
    public void setAmbientSoundId(String id) {
        this.ambientSound = id == null ? "" : id.trim();
        this.ambientTimer = -1;
    }

    public int getAmbientEvery() { return ambientEvery; }
    public void setAmbientEvery(int seconds) {
        this.ambientEvery = Math.max(0, Math.min(600, seconds));
        this.ambientTimer = -1;
    }

    public boolean isAmbientRandom() { return ambientRandom; }
    public void setAmbientRandom(boolean random) { this.ambientRandom = random; }

    public int getFlyCeiling() { return flyCeiling; }
    public void setFlyCeiling(int y) { this.flyCeiling = Math.max(0, y); }

    public void playAngrySound() { playSlot(angrySound, SLOT_ANGRY, 1.0f); }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        net.minecraft.sounds.SoundEvent own = firstPlayingRest(hurtSound, SLOT_HURT);
        return own != null ? own : super.getHurtSound(source);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        net.minecraft.sounds.SoundEvent own = firstPlayingRest(deathSound, SLOT_DEATH);
        return own != null ? own : super.getDeathSound();
    }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos,
                                 net.minecraft.world.level.block.state.BlockState state) {
        java.util.List<net.minecraft.sounds.SoundEvent> own = pickSounds(stepSound, SLOT_STEP);
        if (own.isEmpty()) {
            super.playStepSound(pos, state);
            return;
        }
        for (net.minecraft.sounds.SoundEvent sound : own) this.playSound(sound, 0.15f, voicePitch / 100.0f);
    }

    private int jitterFor(int everySeconds) {
        int base = Math.max(1, everySeconds) * 20;
        return base / 2 + this.random.nextInt(base + 1);
    }

    private boolean onTheBeat(int everySeconds) {
        int base = Math.max(1, everySeconds) * 20;
        return this.tickCount > 0 && this.tickCount % base == 0;
    }

    private void tickTimedAnimation() {
        if (getTimedAnimation().isEmpty() || getTimedEvery() <= 0) return;
        if (isTimedRandom()) {
            if (timedTimer < 0) {
                timedTimer = jitterFor(getTimedEvery());
                return;
            }
            if (--timedTimer > 0) return;
            timedTimer = jitterFor(getTimedEvery());
        } else if (!onTheBeat(getTimedEvery())) {
            return;
        }
        playAnimationOnce(getTimedAnimation());
    }

    private void tickParticleFx() {
        String want = getParticleFx();
        if (want.isEmpty()) {
            fxCache = null;
            fxCacheName = "";
            return;
        }
        if (!want.equals(fxCacheName) || this.tickCount % 20 == 0) {
            net.minecraft.server.MinecraftServer server = this.level().getServer();
            fxCache = server == null ? null
                    : net.fugginbeenus.notchcurrency.npc.particle.NpcParticleState.get(server).get(want);
            fxCacheName = want;
        }
    }

    private void tickAmbientSound() {
        if (ambientSound.isEmpty() || ambientEvery <= 0) return;
        if (ambientRandom) {
            if (ambientTimer < 0) {
                ambientTimer = jitterFor(ambientEvery);
                return;
            }
            if (--ambientTimer > 0) return;
            ambientTimer = jitterFor(ambientEvery);
        } else if (!onTheBeat(ambientEvery)) {
            return;
        }
        playSlot(ambientSound, SLOT_AMBIENT, 1.0f);
    }

    private void tickFlyCeiling() {
        if (flyCeiling <= 0 || !this.isNoGravity()) return;
        if (this.getY() < flyCeiling) return;
        net.minecraft.world.phys.Vec3 move = this.getDeltaMovement();
        if (move.y > 0) this.setDeltaMovement(move.x, 0, move.z);
    }

    public static final int MAX_BILLBOARD_LINES = 4;
    public static final int MAX_BILLBOARD_LINE_LENGTH = 48;

    public String getBillboard() { return this.entityData.get(BILLBOARD); }

    public void setBillboard(String text) {
        if (text == null || text.isBlank()) {
            this.entityData.set(BILLBOARD, "");
            return;
        }
        StringBuilder out = new StringBuilder();
        int lines = 0;
        for (String line : text.split("\\n", -1)) {
            if (lines >= MAX_BILLBOARD_LINES) break;
            String trimmed = line.length() > MAX_BILLBOARD_LINE_LENGTH
                    ? line.substring(0, MAX_BILLBOARD_LINE_LENGTH) : line;
            if (lines > 0) out.append('\n');
            out.append(trimmed);
            lines++;
        }
        this.entityData.set(BILLBOARD, out.toString());
    }

    public float getBodyOffset() { return this.entityData.get(BODY_OFFSET); }
    public void setBodyOffset(float offset) {
        this.entityData.set(BODY_OFFSET, Math.max(-2.0f, Math.min(2.0f, offset)));
    }

    public float getNameOffset() { return this.entityData.get(NAME_OFFSET); }
    public void setNameOffset(float offset) {
        this.entityData.set(NAME_OFFSET, Math.max(-2.0f, Math.min(3.0f, offset)));
    }

    public void setAppearance(String model, String skinType, String skinValue, boolean slim,
                              float scaleX, float scaleY, float scaleZ, float nameOffset) {
        setModelId(model);
        setSkinType(skinType);
        setSkinValue(skinValue);
        setSlim(slim);
        setScale(scaleX);
        setScaleY(scaleY);
        setScaleZ(scaleZ);
        setNameOffset(nameOffset);
    }

    public Behavior getBehavior() { return behavior; }

    public void setBehavior(Behavior b) {
        this.behavior = b == null ? Behavior.STATIONARY : b;
        applyBehaviorGoals();
    }

    public int getWanderRadius() { return wanderRadius; }

    public void setWanderRadius(int radius) {
        this.wanderRadius = Math.max(4, Math.min(64, radius));
        applyBehaviorGoals();
    }

    public void setHome(net.minecraft.core.BlockPos pos) {
        this.homePos = pos == null ? null : pos.immutable();
        applyBehaviorGoals();
    }

    public java.util.List<net.minecraft.core.BlockPos> getWaypoints() { return waypoints; }

    public boolean addWaypoint(net.minecraft.core.BlockPos pos) {
        if (waypoints.size() >= 16) return false;
        waypoints.add(pos.immutable());
        return true;
    }

    public void clearWaypoints() {
        waypoints.clear();
    }

    public boolean removeLastWaypoint() {
        if (waypoints.isEmpty()) return false;
        waypoints.remove(waypoints.size() - 1);
        return true;
    }

    public float getPatrolSpeed() { return patrolSpeed; }
    public void setPatrolSpeed(float speed) { this.patrolSpeed = Math.max(0.3f, Math.min(1.5f, speed)); }

    public int getPatrolWaitTicks() { return patrolWaitTicks; }
    public void setPatrolWaitTicks(int ticks) { this.patrolWaitTicks = Math.max(0, Math.min(600, ticks)); }

    public net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree getDialogue() { return dialogue; }

    public void setDialogue(net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree tree) {
        this.dialogue = tree == null ? new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree() : tree;
    }

    public DialogueMode getDialogueMode() { return dialogueMode; }
    public void setDialogueMode(DialogueMode mode) { this.dialogueMode = mode == null ? DialogueMode.WINDOW : mode; }

    public net.fugginbeenus.notchcurrency.npc.action.NpcActions getActions() { return actions; }

    public void setActions(net.fugginbeenus.notchcurrency.npc.action.NpcActions a) {
        this.actions = a == null ? new net.fugginbeenus.notchcurrency.npc.action.NpcActions() : a;
    }

    public net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule getSchedule() { return schedule; }

    public void setSchedule(net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule s) {
        this.schedule = s == null ? new net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule() : s;
        this.scheduleActive = -1;
    }

    public boolean isRoleOpenNow() {
        if (!schedule.isActive() || !schedule.enforceHours()) return true;
        var entry = schedule.activeAt(this.level().getDayTime());
        return entry == null || entry.roleOpen();
    }

    public String closedLineNow() {
        var entry = schedule.isActive() ? schedule.activeAt(this.level().getDayTime()) : null;
        if (entry != null && !entry.closedLine().isBlank()) return entry.closedLine();
        return "Sorry, we're closed right now.";
    }

    public void fire(net.fugginbeenus.notchcurrency.npc.action.NpcTrigger trigger,
                     @Nullable ServerPlayer player) {
        if (this.level().isClientSide || !actions.has(trigger)) return;
        int cooldown = trigger.cooldownTicks();
        if (cooldown > 0) {
            if (lastFiredAge == null) {
                lastFiredAge = new int[net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.values().length];
                java.util.Arrays.fill(lastFiredAge, -100000);
            }
            int slot = trigger.ordinal();
            if (this.tickCount - lastFiredAge[slot] < cooldown) return;
            lastFiredAge[slot] = this.tickCount;
        }
        net.fugginbeenus.notchcurrency.npc.action.NpcActionRunner.run(player, this, actions.get(trigger),
                actions.orderedLines());
    }

    public String getFarewellText() { return farewellText; }

    public String getRawName() { return rawName; }

    public void setRawName(String raw) {
        this.rawName = raw == null ? "" : raw;
        this.textGen = net.fugginbeenus.notchcurrency.text.TextTags.generation();
    }

    public void escapeClickTags() {
        java.util.function.UnaryOperator<String> esc = net.fugginbeenus.notchcurrency.text.TextTags::escapeClicks;
        if (!rawName.isEmpty()) {
            setRawName(esc.apply(rawName));
            setCustomName(net.fugginbeenus.notchcurrency.text.TextTags.parse(rawName));
        }
        setSubtitle(esc.apply(getSubtitle()));
        setBillboard(esc.apply(getBillboard()));
        farewellText = esc.apply(farewellText);
        for (var node : dialogue.nodes().values()) {
            node.setText(esc.apply(node.text()));
            for (var choice : node.choices()) choice.setLabel(esc.apply(choice.label()));
        }
        for (var trigger : net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.values()) {
            for (var a : actions.get(trigger)) a.setValue(esc.apply(a.value()));
        }
        var entries = new java.util.ArrayList<net.fugginbeenus.notchcurrency.npc.schedule.ScheduleEntry>();
        for (var entry : schedule.entries()) {
            for (var a : entry.onBegin()) a.setValue(esc.apply(a.value()));
            entries.add(entry.withClosedLine(esc.apply(entry.closedLine())));
        }
        schedule.setEntries(entries);
    }
    public void setFarewellText(String text) { this.farewellText = text == null ? "" : text; }

    public String getRequiredPermission() { return requiredPermission; }
    public void setRequiredPermission(String node) { this.requiredPermission = node == null ? "" : node; }

    public boolean isProtectedNpc() { return protectedNpc; }
    public void setProtectedNpc(boolean p) { this.protectedNpc = p; }

    public boolean opensDoors() { return opensDoors; }

    public void setOpensDoors(boolean open) {
        this.opensDoors = open;
        applyDoorCapability();
    }

    private void applyDoorCapability() {
        if (this.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation nav) {
            nav.setCanOpenDoors(opensDoors);
            //? if >=1.21.11 {
            /*if (nav.getNodeEvaluator() != null) nav.getNodeEvaluator().setCanPassDoors(true);
            *///?} else {
            nav.setCanPassDoors(true);
            //?}
            if (nav.getNodeEvaluator() != null) nav.getNodeEvaluator().setCanOpenDoors(opensDoors);
        }
        if (opensDoors && doorGoal == null) {
            doorGoal = new net.minecraft.world.entity.ai.goal.OpenDoorGoal(this, true);
            this.goalSelector.addGoal(1, doorGoal);
        } else if (!opensDoors && doorGoal != null) {
            this.goalSelector.removeGoal(doorGoal);
            doorGoal = null;
        }
    }

    private boolean flyingMovement;

    private void applyMovementMode() {
        boolean floating = this.isNoGravity();
        if (floating == flyingMovement) return;
        flyingMovement = floating;
        if (floating) {
            this.moveControl = new net.minecraft.world.entity.ai.control.FlyingMoveControl(this, 20, true);
            this.navigation = new net.minecraft.world.entity.ai.navigation.FlyingPathNavigation(this, this.level());
        } else {
            this.moveControl = new net.minecraft.world.entity.ai.control.MoveControl(this);
            this.navigation = this.createNavigation(this.level());
        }
        applyDoorCapability();
    }

    @Override
    public void setNoGravity(boolean noGravity) {
        super.setNoGravity(noGravity);
        applyMovementMode();
    }

    public boolean isLeashable() { return leashable; }
    public void setLeashable(boolean l) { this.leashable = l; }

    public boolean isNpcPushable() { return pushable; }
    public void setNpcPushable(boolean p) { this.pushable = p; }

    public boolean isHostileToPlayers() { return hostileToPlayers; }
    public void setHostileToPlayers(boolean h) {
        if (this.hostileToPlayers != h) {
            this.hostileToPlayers = h;
            applyBehaviorGoals();
        }
    }

    public boolean fightsBack() { return fightsBack; }
    public void setFightsBack(boolean f) {
        if (this.fightsBack != f) {
            this.fightsBack = f;
            applyBehaviorGoals();
        }
    }

    @Override
    public boolean isPushable() {
        return pushable;
    }

    public String getFollowPlayerName() { return followPlayerName; }
    public void setFollowPlayerName(String name) {
        this.followPlayerName = name == null ? "" : name.trim();
        if (this.followPlayerName.length() > 16) this.followPlayerName = this.followPlayerName.substring(0, 16);
    }

    @Nullable
    public Player resolveFollowTarget() {
        if (!followPlayerName.isEmpty() && this.level().getServer() != null) {
            return this.level().getServer().getPlayerList().getPlayerByName(followPlayerName);
        }
        return owner != null ? this.level().getPlayerByUUID(owner) : null;
    }

    public boolean isAlly(@Nullable net.minecraft.world.entity.Entity other) {
        if (factionId.isEmpty() || other == null) return false;
        String mine = net.fugginbeenus.notchcurrency.npc.faction.Faction.rootId(factionId);
        if (other instanceof NotchNpcEntity npc) {
            return mine.equals(net.fugginbeenus.notchcurrency.npc.faction.Faction.rootId(npc.getFactionId()));
        }
        if (other instanceof ServerPlayer sp) {
            return mine.equals(net.fugginbeenus.notchcurrency.npc.faction.FactionState
                    .get(sp.serverLevel()).factionIdOf(sp.getUUID()));
        }
        return false;
    }

    public boolean isRivalFaction(@Nullable net.minecraft.world.entity.Entity other) {
        if (factionId.isEmpty() || other == null) return false;
        String theirs = null;
        if (other instanceof NotchNpcEntity npc) {
            theirs = npc.getFactionId();
        } else if (other instanceof ServerPlayer sp) {
            theirs = net.fugginbeenus.notchcurrency.npc.faction.FactionState
                    .get(sp.serverLevel()).factionIdOf(sp.getUUID());
        }
        return theirs != null && !theirs.isEmpty() && !net.fugginbeenus.notchcurrency.npc.faction.Faction.rootId(theirs)
                .equals(net.fugginbeenus.notchcurrency.npc.faction.Faction.rootId(factionId));
    }

    public int getActionSweepVersion() { return actionSweepVersion; }
    public void setActionSweepVersion(int version) { this.actionSweepVersion = version; }

    public String getFactionId() { return factionId; }
    public boolean usesFactionBank() { return usesFactionBank; }
    public void setUsesFactionBank(boolean on) { this.usesFactionBank = on; }
    public long getLoanLimit() { return loanLimit; }
    public int getLoanDays() { return loanDays; }
    public int getLoanInterest() { return loanInterest; }
    public boolean loanTermsByAdmin() { return loanTermsByAdmin; }
    public void setLoanTerms(long limit, int days, int interest, boolean byAdmin) {
        this.loanLimit = limit;
        this.loanDays = days;
        this.loanInterest = interest;
        this.loanTermsByAdmin = byAdmin;
    }
    public void setFactionId(String id) {
        String next = id == null ? "" : id;
        if (!this.factionId.equals(next)) {
            this.factionId = next;
            this.usesFactionBank = false;
            applyBehaviorGoals();
        }
    }

    public boolean protectsOwner() { return protectOwner; }
    public void setProtectOwner(boolean protect) {
        if (this.protectOwner != protect) {
            this.protectOwner = protect;
            applyBehaviorGoals();
        }
    }

    public boolean fightsRivalFactions() { return fightRivalFactions; }
    public void setFightRivalFactions(boolean fight) {
        if (this.fightRivalFactions != fight) {
            this.fightRivalFactions = fight;
            applyBehaviorGoals();
        }
    }

    public boolean attacksMonsters() { return attackMonsters; }
    public void setAttackMonsters(boolean attack) {
        if (this.attackMonsters != attack) {
            this.attackMonsters = attack;
            applyBehaviorGoals();
        }
    }

    public boolean avoidsMonsters() { return avoidMonsters; }
    public void setAvoidMonsters(boolean avoid) {
        if (this.avoidMonsters != avoid) {
            this.avoidMonsters = avoid;
            applyBehaviorGoals();
        }
    }

    public boolean watchesPlayers() { return watchPlayers; }
    public void setWatchPlayers(boolean watch) {
        this.watchPlayers = watch;
        if (lookGoal != null) {
            this.goalSelector.removeGoal(lookGoal);
            if (watch) this.goalSelector.addGoal(6, lookGoal);
        }
    }

    public int getVisibility() { return visibility; }
    public void setVisibility(int vis) { this.visibility = Math.max(0, Math.min(2, vis)); }

    public boolean isManualInvisible() { return manualInvisible; }
    public void setManualInvisible(boolean inv) { this.manualInvisible = inv; }

    public String getCustomRoleId() { return customRoleId; }
    public void setCustomRoleId(String id) { this.customRoleId = id == null ? "" : id; }

    public boolean isRuleHidden() {
        if (visibility == VIS_DAY) return !this.level().isDay();
        if (visibility == VIS_NIGHT) return this.level().isDay();
        return false;
    }

    @Override
    //? if >=1.21 {
    /*public boolean canBeLeashed() {
        return leashable && super.canBeLeashed();
    }
    *///?} else {
    public boolean canBeLeashed(Player player) {
        return leashable && super.canBeLeashed(player);
    }
    //?}

    public int getRegen() { return regen; }
    public void setRegen(int r) { this.regen = Math.max(0, Math.min(10, r)); }

    public void setBaseStats(int maxHealth, int speedPct) {
        int hp = Math.max(2, Math.min(100, maxHealth));
        double speed = Math.max(0.1, Math.min(0.6, speedPct / 100.0));
        var health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) health.setBaseValue(hp);
        var move = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (move != null) move.setBaseValue(speed);
        this.setHealth(hp);
    }

    public java.util.List<String> debugSummary(ServerPlayer viewer) {
        java.util.List<String> out = new java.util.ArrayList<>();
        out.add("behavior=" + behavior + " radius=" + wanderRadius
                + " home=" + (homePos == null ? "none" : homePos.toShortString()));
        Player resolvedOwner = owner == null ? null : this.level().getPlayerByUUID(owner);
        out.add("owner=" + (owner == null ? "none" : ownerName)
                + " resolved=" + (resolvedOwner != null)
                + " distToYou=" + String.format("%.1f", Math.sqrt(this.distanceToSqr(viewer))));
        out.add("movementGoals=" + behaviorGoals.size()
                + " navIdle=" + this.getNavigation().isDone()
                + " despawnCounter=" + this.getNoActionTime());
        out.add("onGround=" + this.onGround() + " noGravity=" + this.isNoGravity()
                + " aiDisabled=" + this.isNoAi()
                + " speedAttr=" + this.getAttributeValue(Attributes.MOVEMENT_SPEED)
                + " followRange=" + this.getAttributeValue(Attributes.FOLLOW_RANGE));
        return out;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FLYING_SPEED, 0.3);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
        this.goalSelector.addGoal(0, new TalkGoal());
        this.lookGoal = new LookAtPlayerGoal(this, Player.class, 8.0f);
        this.goalSelector.addGoal(6, lookGoal);
    }

    public void startTalking(Player player) {
        this.talkingTo = player.getUUID();
        this.talkingTicks = 160;
    }

    private class TalkGoal extends net.minecraft.world.entity.ai.goal.Goal {
        TalkGoal() {
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Nullable
        private Player partner() {
            if (talkingTo == null || talkingTicks <= 0) return null;
            Player p = level().getPlayerByUUID(talkingTo);
            if (p == null || p.isRemoved() || distanceToSqr(p) > 100.0) return null;
            return p;
        }

        @Override
        public boolean canUse() {
            return partner() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return partner() != null;
        }

        @Override
        public void start() {
            getNavigation().stop();
        }

        @Override
        public void tick() {
            talkingTicks--;
            getNavigation().stop();
            Player p = partner();
            if (p != null) {
                getLookControl().setLookAt(p, 30.0f, 30.0f);
            }
        }

        @Override
        public void stop() {
            talkingTo = null;
            talkingTicks = 0;
        }
    }

    private void applyBehaviorGoals() {
        for (net.minecraft.world.entity.ai.goal.Goal g : behaviorGoals) {
            this.goalSelector.removeGoal(g);
        }
        behaviorGoals.clear();
        for (net.minecraft.world.entity.ai.goal.Goal g : behaviorTargetGoals) {
            this.targetSelector.removeGoal(g);
        }
        behaviorTargetGoals.clear();
        this.setTarget(null);

        if (avoidMonsters) {
            net.minecraft.world.entity.ai.goal.Goal flee = new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(
                    this, net.minecraft.world.entity.monster.Monster.class, 8.0f, 1.0, 1.25);
            this.goalSelector.addGoal(1, flee);
            behaviorGoals.add(flee);
        }

        switch (movementBehavior()) {
            case WANDER -> {
                net.minecraft.world.entity.ai.goal.Goal wander =
                        new net.minecraft.world.entity.ai.goal.RandomStrollGoal(this, 0.8, 40, false);
                this.goalSelector.addGoal(2, wander);
                behaviorGoals.add(wander);
                applyHomeLeash();
            }
            case FOLLOW_OWNER -> {
                net.minecraft.world.entity.ai.goal.Goal follow = new NpcFollowOwnerGoal(this, 1.15);
                this.goalSelector.addGoal(2, follow);
                behaviorGoals.add(follow);
                this.clearRestriction();
            }
            case PATROL -> {
                net.minecraft.world.entity.ai.goal.Goal patrol = new NpcPatrolGoal(this);
                this.goalSelector.addGoal(2, patrol);
                behaviorGoals.add(patrol);
                this.clearRestriction();
            }
            case GUARD -> {
                net.minecraft.world.entity.ai.goal.Goal stroll =
                        new net.minecraft.world.entity.ai.goal.RandomStrollGoal(this, 0.6, 80, false);
                this.goalSelector.addGoal(5, stroll);
                behaviorGoals.add(stroll);
                applyHomeLeash();
            }
            case STATIONARY -> this.clearRestriction();
        }

        boolean fights = behavior == Behavior.GUARD || hostileToPlayers || fightsBack
                || attackMonsters || protectOwner || fightRivalFactions;
        if (fights) {
            net.minecraft.world.entity.ai.goal.Goal melee =
                    new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1.1, true);
            this.goalSelector.addGoal(2, melee);
            behaviorGoals.add(melee);
        }
        if (behavior == Behavior.GUARD || attackMonsters) {
            net.minecraft.world.entity.ai.goal.Goal targets = new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(
                    this, net.minecraft.world.entity.monster.Monster.class, 10, true, false,
                    //? if >=1.21.11 {
                    /*(e, checkLevel) -> !(e instanceof net.minecraft.world.entity.monster.Creeper));
                    *///?} else {
                    e -> !(e instanceof net.minecraft.world.entity.monster.Creeper));
                    //?}
            this.targetSelector.addGoal(1, targets);
            behaviorTargetGoals.add(targets);
        }
        if (protectOwner) {
            net.minecraft.world.entity.ai.goal.Goal protect = new NpcProtectOwnerGoal(this);
            this.targetSelector.addGoal(1, protect);
            behaviorTargetGoals.add(protect);
        }
        if (hostileToPlayers) {
            net.minecraft.world.entity.ai.goal.Goal huntPlayers = new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(
                    this, net.minecraft.world.entity.player.Player.class, 10, true, false,
                    //? if >=1.21.11 {
                    /*(e, checkLevel) -> !isAlly(e));
                    *///?} else {
                    e -> !isAlly(e));
                    //?}
            this.targetSelector.addGoal(2, huntPlayers);
            behaviorTargetGoals.add(huntPlayers);
        }
        if (fightRivalFactions && !factionId.isEmpty()) {
            net.minecraft.world.entity.ai.goal.Goal rivals = new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(
                    this, net.minecraft.world.entity.LivingEntity.class, 10, true, false,
                    //? if >=1.21.11 {
                    /*(e, checkLevel) -> isRivalFaction(e));
                    *///?} else {
                    this::isRivalFaction);
                    //?}
            this.targetSelector.addGoal(2, rivals);
            behaviorTargetGoals.add(rivals);
        }
        if (fightsBack) {
            net.minecraft.world.entity.ai.goal.Goal revenge = new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this);
            this.targetSelector.addGoal(1, revenge);
            behaviorTargetGoals.add(revenge);
        }
        applyDoorCapability();
    }

    private Behavior movementBehavior() {
        return scheduleBehavior != null ? scheduleBehavior : behavior;
    }

    @Nullable
    private net.minecraft.core.BlockPos leashHome() {
        return scheduleBehavior != null ? scheduleHome : homePos;
    }

    private int leashRadius() {
        return scheduleBehavior != null ? scheduleRadius : wanderRadius;
    }

    private void applyHomeLeash() {
        net.minecraft.core.BlockPos home = leashHome();
        if (home != null) {
            this.restrictTo(home, Math.max(2, leashRadius()));
        }
    }

    private net.minecraft.server.level.ServerBossEvent bossEvent;

    private void tickBossBar() {
        if (!showsBossBar()) {
            if (bossEvent != null) {
                bossEvent.removeAllPlayers();
                bossEvent = null;
            }
            return;
        }
        if (!(this.level() instanceof net.minecraft.server.level.ServerLevel world)) return;

        if (bossEvent == null) {
            //? if >=26.1 {
            /*bossEvent = new net.minecraft.server.level.ServerBossEvent(java.util.UUID.randomUUID(),
                    this.getDisplayName(),
                    net.minecraft.world.BossEvent.BossBarColor.RED,
                    net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS);
            *///?} else {
            bossEvent = new net.minecraft.server.level.ServerBossEvent(this.getDisplayName(),
                    net.minecraft.world.BossEvent.BossBarColor.RED,
                    net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS);
            //?}
        }
        bossEvent.setName(this.getDisplayName());
        bossEvent.setProgress(Math.max(0.0f, Math.min(1.0f, this.getHealth() / this.getMaxHealth())));

        java.util.List<net.minecraft.server.level.ServerPlayer> near =
                world.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class,
                        this.getBoundingBox().inflate(BOSS_BAR_RANGE));
        for (net.minecraft.server.level.ServerPlayer sp : near) {
            if (!bossEvent.getPlayers().contains(sp)) bossEvent.addPlayer(sp);
        }
        for (net.minecraft.server.level.ServerPlayer sp :
                new java.util.ArrayList<>(bossEvent.getPlayers())) {
            if (!near.contains(sp)) bossEvent.removePlayer(sp);
        }
    }

    private static final double BOSS_BAR_RANGE = 24.0;

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            tickBossBar();
            tickAmbientSound();
            tickTimedAnimation();
            tickParticleFx();
            tickFlyCeiling();
            if (movementBehavior() == Behavior.STATIONARY) {
                net.minecraft.core.BlockPos post = leashHome();
                if (this.getTarget() != null && this.getTarget().isAlive()) {
                } else if (post != null && this.distanceToSqr(
                        post.getX() + 0.5, post.getY(), post.getZ() + 0.5) > 2.25) {
                    this.getNavigation().moveTo(
                            post.getX() + 0.5, post.getY(), post.getZ() + 0.5, 1.0);
                } else {
                    this.getNavigation().stop();
                    this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                    holdScheduleFacing();
                }
            }
            if (!this.isPassenger()) {
                net.minecraft.world.entity.Pose want = entityPoseFor(getNpcPose());
                if (this.getPose() != want) {
                    this.setPose(want);
                }
            }
            if (regen > 0 && this.tickCount % 100 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(regen * 0.5f);
            }
            if (this.tickCount % 20 == 0) {
                boolean hidden = manualInvisible || isRuleHidden();
                if (this.isInvisible() != hidden) this.setInvisible(hidden);
            }
            boolean settled = talkingTo == null
                    && this.getTarget() == null
                    && !this.isSleeping()
                    && this.getNavigation().isDone()
                    && this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4;
            if (this.entityData.get(SETTLED) != settled) this.entityData.set(SETTLED, settled);
            tickProximity();
            tickNpcChatter();
            if (chatPauseTicks > 0) {
                chatPauseTicks--;
                this.getNavigation().stop();
            }
            tickSchedule();
            tickScheduleSleep();
            net.fugginbeenus.notchcurrency.npc.action.NpcActionSweep.sweep(this);
            if (!rawName.isEmpty() && textGen != net.fugginbeenus.notchcurrency.text.TextTags.generation()) {
                textGen = net.fugginbeenus.notchcurrency.text.TextTags.generation();
                this.setCustomName(net.fugginbeenus.notchcurrency.text.TextTags.parse(rawName));
            }
            if (!ownerIndexed && this.level().getServer() != null) {
                ownerIndexed = true;
                net.fugginbeenus.notchcurrency.npc.NpcOwnerIndex.get(this.level().getServer()).track(this.getUUID(), this.owner);
            }
        }
    }

    private void tickSchedule() {
        boolean runnable = schedule.isActive()
                && net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule.dimensionSupports(this.level());
        if (!runnable) {
            if (scheduleBehavior != null) releaseSchedule();
            return;
        }
        if (this.tickCount % 20 != 0) return;

        int idx = schedule.indexAt(this.level().getDayTime());
        if (idx == scheduleActive) return;

        boolean transition = scheduleActive != -1;
        scheduleActive = idx;
        applyScheduleEntry(schedule.get(idx), transition);
    }

    private void applyScheduleEntry(@Nullable net.fugginbeenus.notchcurrency.npc.schedule.ScheduleEntry entry,
                                    boolean fireActions) {
        if (entry == null) {
            releaseSchedule();
            return;
        }
        scheduleHome = entry.anchor();
        switch (entry.stance()) {
            case WANDER -> {
                scheduleBehavior = Behavior.WANDER;
                scheduleRadius = entry.radius();
            }
            case PATROL -> {
                scheduleBehavior = Behavior.PATROL;
                scheduleHome = null;
            }

            case STAND, SLEEP -> {
                scheduleBehavior = Behavior.STATIONARY;
                scheduleRadius = 2;
            }
        }
        holdPose(entry.stance() == net.fugginbeenus.notchcurrency.npc.schedule.NpcStance.SLEEP
                ? POSE_SLEEPING : -1);
        applyBehaviorGoals();

        if (fireActions && !entry.onBegin().isEmpty()) {
            net.fugginbeenus.notchcurrency.npc.action.NpcActionRunner.run(null, this, entry.onBegin());
        }
    }

    private void tickScheduleSleep() {
        var entry = currentScheduleEntry();
        boolean wantsBed = entry != null
                && entry.stance() == net.fugginbeenus.notchcurrency.npc.schedule.NpcStance.SLEEP
                && entry.anchor() != null;

        if (!wantsBed) {
            if (this.isSleeping()) {
                this.stopSleeping();
                restoreLookGoal();
            }
            return;
        }

        net.minecraft.core.BlockPos bed = bedHead(entry.anchor());
        if (this.isSleeping()) {
            if (!(this.level().getBlockState(bed).getBlock() instanceof net.minecraft.world.level.block.BedBlock)) {
                this.stopSleeping();
                restoreLookGoal();
                return;
            }
            this.getNavigation().stop();
            return;
        }

        if (!(this.level().getBlockState(bed).getBlock() instanceof net.minecraft.world.level.block.BedBlock)) return;
        double dx = bed.getX() + 0.5 - this.getX();
        double dz = bed.getZ() + 0.5 - this.getZ();
        if (dx * dx + dz * dz > 4.0 || Math.abs(bed.getY() - this.getY()) > 2.0) return;

        this.startSleeping(bed);
        this.getNavigation().stop();
        if (lookGoal != null) this.goalSelector.removeGoal(lookGoal);
    }

    private net.minecraft.core.BlockPos bedHead(net.minecraft.core.BlockPos pos) {
        net.minecraft.world.level.block.state.BlockState state = this.level().getBlockState(pos);
        if (state.getBlock() instanceof net.minecraft.world.level.block.BedBlock
                && state.getValue(net.minecraft.world.level.block.BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.FOOT) {
            return pos.relative(state.getValue(net.minecraft.world.level.block.BedBlock.FACING));
        }
        return pos;
    }

    private void restoreLookGoal() {
        if (lookGoal == null) return;
        this.goalSelector.removeGoal(lookGoal);
        if (watchPlayers) this.goalSelector.addGoal(6, lookGoal);
    }

    private void holdScheduleFacing() {
        if (talkingTo != null || this.getTarget() != null || this.isSleeping()) return;
        var entry = currentScheduleEntry();
        if (entry == null || entry.stance() != net.fugginbeenus.notchcurrency.npc.schedule.NpcStance.STAND) return;
        float want = entry.facing();
        this.setYRot(want);
        this.setYBodyRot(want);
        this.setYHeadRot(want);
    }

    private void releaseSchedule() {
        scheduleBehavior = null;
        scheduleHome = null;
        scheduleActive = -1;
        holdPose(-1);
        applyBehaviorGoals();
    }

    private void holdPose(int wanted) {
        if (wanted >= 0) {
            if (poseBeforeSchedule < 0) poseBeforeSchedule = getNpcPose();
            if (getNpcPose() != wanted) setNpcPose(wanted);
        } else if (poseBeforeSchedule >= 0) {
            setNpcPose(poseBeforeSchedule);
            poseBeforeSchedule = -1;
        }
    }

    @Nullable
    public net.fugginbeenus.notchcurrency.npc.schedule.ScheduleEntry currentScheduleEntry() {
        if (!schedule.isActive()) return null;
        if (!net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule.dimensionSupports(this.level())) return null;
        return schedule.activeAt(this.level().getDayTime());
    }

    private int lastNpcChatTick = -100000;
    private int chatPauseTicks = 0;

    public void pauseForChat(int ticks) {
        this.chatPauseTicks = Math.max(this.chatPauseTicks, Math.max(1, ticks));
        this.getNavigation().stop();
    }

    private void tickNpcChatter() {
        var trigger = net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.ON_NPC_NEAR;
        if (!actions.has(trigger)) return;
        if (this.tickCount % PROXIMITY_SCAN_TICKS != 0) return;
        if (manualInvisible || isRuleHidden()) return;
        if (this.tickCount - lastNpcChatTick < actions.npcCooldownSeconds() * 20) return;
        if (!(this.level() instanceof net.minecraft.server.level.ServerLevel world)) return;

        double radius = actions.proximityRadius();
        boolean playerNear = false;
        for (net.minecraft.world.entity.player.Player p : world.players()) {
            if (p.distanceToSqr(this) <= radius * radius) { playerNear = true; break; }
        }
        if (!playerNear) return;

        String wanted = actions.npcNameFilter();
        NotchNpcEntity partner = null;
        for (NotchNpcEntity other : world.getEntitiesOfClass(NotchNpcEntity.class,
                this.getBoundingBox().inflate(radius))) {
            if (other == this || !other.isAlive()) continue;
            if (!wanted.isEmpty()
                    && !wanted.equalsIgnoreCase(net.fugginbeenus.notchcurrency.npc.NpcText.npcName(other))) continue;
            partner = other;
            break;
        }
        if (partner == null) return;

        lastNpcChatTick = this.tickCount;
        pauseForChat(40);
        this.getLookControl().setLookAt(partner, 30.0f, 30.0f);
        partner.getLookControl().setLookAt(this, 30.0f, 30.0f);
        net.fugginbeenus.notchcurrency.npc.action.NpcActionRunner.run(null, this,
                actions.get(trigger), actions.orderedLines());
    }

    private void tickProximity() {
        if (!actions.has(net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.ON_PROXIMITY)) return;
        if (this.tickCount % PROXIMITY_SCAN_TICKS != 0) return;
        if (manualInvisible || isRuleHidden()) return;

        if (proximityInside == null) {
            proximityInside = new java.util.HashSet<>();
            proximityFired = new java.util.HashMap<>();
        }
        double radius = actions.proximityRadius();
        double enterSq = radius * radius;
        double leaveSq = (radius + 2.0) * (radius + 2.0);

        for (net.minecraft.world.entity.player.Player generic : this.level().players()) {
            if (!(generic instanceof ServerPlayer player)) continue;
            if (player.isSpectator() || !player.isAlive()) continue;
            java.util.UUID id = player.getUUID();
            double distanceSq = player.distanceToSqr(this);
            if (!proximityInside.contains(id)) {
                if (distanceSq > enterSq) continue;
                proximityInside.add(id);
                Integer last = proximityFired.get(id);
                if (last == null || this.tickCount - last >= PROXIMITY_RECHARGE_TICKS) {
                    proximityFired.put(id, this.tickCount);
                    fire(net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.ON_PROXIMITY, player);
                }
            } else if (distanceSq > leaveSq) {
                proximityInside.remove(id);
            }
        }

        proximityInside.removeIf(id -> this.level().getPlayerByUUID(id) == null);
        proximityFired.entrySet().removeIf(e ->
                !proximityInside.contains(e.getKey()) && this.tickCount - e.getValue() > PROXIMITY_RECHARGE_TICKS);
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity entity) {
        if (pushable) super.doPush(entity);
    }

    @Override
    public void checkDespawn() {
        this.noActionTime = 0;
    }

    public NpcRole getRole() { return role; }
    public void setRole(NpcRole role) { this.role = role == null ? NpcRole.NONE : role; }

    @Nullable public UUID getRoleTarget() { return roleTarget; }
    public void setRoleTarget(@Nullable UUID target) { this.roleTarget = target; }

    public OwnerType getOwnerType() { return ownerType; }
    public void setOwnerType(OwnerType t) { this.ownerType = t == null ? OwnerType.PLAYER : t; }

    @Nullable public UUID getOwner() { return owner; }
    public String getOwnerName() { return ownerName; }

    public void setOwner(@Nullable UUID uuid, String name) {
        this.owner = uuid;
        this.ownerName = name == null ? "" : name;
        this.ownerType = uuid == null ? OwnerType.SERVER : OwnerType.PLAYER;
        this.ownerIndexed = false;
    }

    private boolean ownerIndexed = false;

    @Override
    public void remove(net.minecraft.world.entity.Entity.RemovalReason reason) {
        super.remove(reason);
        if (reason.shouldDestroy() && !this.level().isClientSide && this.level().getServer() != null) {
            net.fugginbeenus.notchcurrency.npc.NpcOwnerIndex.get(this.level().getServer()).untrack(this.getUUID());
        }
    }

    public boolean isOwnedBy(Player player) {
        return owner != null && owner.equals(player.getUUID());
    }

    public boolean canEdit(ServerPlayer player) {
        return isOwnedBy(player) || net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player,
                net.fugginbeenus.notchcurrency.compat.Perms.NPC);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return super.mobInteract(player, hand);
        }
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer sp) {
            if (isRuleHidden() && !canEdit(sp)) {
                return InteractionResult.PASS;
            }
            if (!requiredPermission.isEmpty() && !canEdit(sp) && !net.fugginbeenus.notchcurrency.compat.Perms.has(
                    sp, requiredPermission, net.fugginbeenus.notchcurrency.compat.Perms.isOperator(sp))) {
                net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("You need permission to use this NPC.")
                        .withStyle(net.minecraft.ChatFormatting.RED));
                return InteractionResult.SUCCESS;
            }
            if (sp.isShiftKeyDown() && canEdit(sp)) {
                NotchNpcManager.openEditor(sp, this);
                return InteractionResult.SUCCESS;
            }
            startTalking(player);
            playVoice();
            net.fugginbeenus.notchcurrency.economy.bounty.QuestManager.onTalkedTo(sp, this);
            fire(net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.ON_INTERACT, sp);
            if (!net.fugginbeenus.notchcurrency.npc.dialogue.NpcDialogueManager.open(sp, this)) {
                NotchNpcManager.dispatchRole(sp, this);
            }
        }
        return InteractionResult.SUCCESS;
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level,
                              DamageSource source, float amount) {
    *///?} else {
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide()) return false;
    //?}

        if (!this.isDeadOrDying() && amount > 0) {
            fire(net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.ON_HURT,
                    source.getEntity() instanceof ServerPlayer p ? p : null);
        }
        if (protectedNpc && (owner != null || ownerType == OwnerType.SERVER)) {
            if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                //? if >=1.21.11 {
                /*return super.hurtServer(level, source, amount);
                *///?} else {
                return super.hurt(source, amount);
                //?}
            }
            if (fightsBack && source.getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker) {
                this.setLastHurtByMob(attacker);
            }
            return false;
        }
        //? if >=1.21.11 {
        /*return super.hurtServer(level, source, amount);
        *///?} else {
        return super.hurt(source, amount);
        //?}
    }

    @Override
    public void die(DamageSource source) {
        fire(net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.ON_DEATH,
                source.getEntity() instanceof ServerPlayer p ? p : null);
        super.die(source);
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean killedEntity(net.minecraft.server.level.ServerLevel world,
                                net.minecraft.world.entity.LivingEntity other,
                                DamageSource cause) {
        boolean result = super.killedEntity(world, other, cause);
    *///?} else {
    @Override
    public boolean killedEntity(net.minecraft.server.level.ServerLevel world,
                                 net.minecraft.world.entity.LivingEntity other) {
        boolean result = super.killedEntity(world, other);
    //?}
        fire(net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.ON_KILL,
                other instanceof ServerPlayer p ? p : null);
        return result;
    }

    //? if >=1.21.11 {
    /*@Override
    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        CompoundTag nbt = new CompoundTag();
        writeConfig(nbt);
        nbt.putBoolean("LoanTermsAdmin", loanTermsByAdmin);
        net.fugginbeenus.notchcurrency.compat.Nbt.copyInto(nbt, out);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        this.setPersistenceRequired();
        CompoundTag nbt = net.fugginbeenus.notchcurrency.compat.Nbt.readAll(in);
        readConfig(nbt);
        loanTermsByAdmin = nbt.getBoolean("LoanTermsAdmin");
    }
    *///?} else {
    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        writeConfig(nbt);
        nbt.putBoolean("LoanTermsAdmin", loanTermsByAdmin);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        this.setPersistenceRequired();
        readConfig(nbt);
        loanTermsByAdmin = nbt.getBoolean("LoanTermsAdmin");
    }
    //?}

    public void writeConfig(CompoundTag nbt) {
        nbt.putString("Role", role.name());
        if (roleTarget != null) net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(nbt, "RoleTarget", roleTarget);
        nbt.putString("OwnerType", ownerType.name());
        if (owner != null) net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(nbt, "Owner", owner);
        nbt.putString("OwnerName", ownerName);
        nbt.putString("Model", getModelId());
        nbt.putString("SkinType", getSkinType());
        nbt.putString("SkinValue", getSkinValue());
        nbt.putBoolean("Slim", isSlim());
        nbt.putBoolean("TalkBubble", showsTalkBubble());
        nbt.putFloat("Scale", npcScale());
        nbt.putFloat("ScaleY", getScaleY());
        nbt.putFloat("ScaleZ", getScaleZ());
        if (hasTint()) nbt.putInt("Tint", getTint());
        if (getAlpha() < 1.0f) nbt.putFloat("Alpha", getAlpha());
        if (getHitboxWidth() != 1.0f) nbt.putFloat("HitboxW", getHitboxWidth());
        if (getHitboxHeight() != 1.0f) nbt.putFloat("HitboxH", getHitboxHeight());
        if (showsBossBar()) nbt.putBoolean("BossBar", true);
        nbt.putFloat("NameOffset", getNameOffset());
        nbt.putFloat("BodyOffset", getBodyOffset());
        nbt.putString("Billboard", getBillboard());
        nbt.putInt("NpcPose", getNpcPose());
        nbt.put("CustomPose", this.entityData.get(CUSTOM_POSE).copy());
        nbt.putInt("PoseAnim", getPoseAnim());
        nbt.putString("IdleAnim", getIdleAnimation());
        if (!getCustomClip().isEmpty()) nbt.putString("CustomClip", getCustomClip());
        nbt.putString("Behavior", behavior.name());
        nbt.putInt("WanderRadius", wanderRadius);
        nbt.putFloat("PatrolSpeed", patrolSpeed);
        nbt.putInt("PatrolWait", patrolWaitTicks);
        if (homePos != null) {
            nbt.putIntArray("Home", new int[]{homePos.getX(), homePos.getY(), homePos.getZ()});
        }
        net.minecraft.nbt.ListTag wps = new net.minecraft.nbt.ListTag();
        for (net.minecraft.core.BlockPos wp : waypoints) {
            wps.add(new net.minecraft.nbt.IntArrayTag(new int[]{wp.getX(), wp.getY(), wp.getZ()}));
        }
        nbt.put("Waypoints", wps);
        nbt.put("Dialogue", dialogue.toNbt());
        nbt.putString("DialogueMode", dialogueMode.name());
        nbt.putString("Farewell", farewellText);
        if (!rawName.isEmpty()) nbt.putString("RawName", rawName);
        if (!requiredPermission.isEmpty()) nbt.putString("NeedsPermission", requiredPermission);
        if (!actions.isEmpty()) nbt.put("Actions", actions.toNbt());
        if (schedule.isEnabled() || !schedule.isEmpty()) nbt.put("Schedule", schedule.toNbt());
        if (poseBeforeSchedule >= 0) nbt.putInt("PoseBeforeSchedule", poseBeforeSchedule);
        if (!getSubtitle().isEmpty()) nbt.putString("Subtitle", getSubtitle());
        if (!voiceSound.isEmpty()) nbt.putString("Voice", voiceSound);
        if (voicePitch != 100) nbt.putInt("VoicePitch", voicePitch);
        if (!hurtSound.isEmpty()) nbt.putString("HurtSound", hurtSound);
        if (!deathSound.isEmpty()) nbt.putString("DeathSound", deathSound);
        if (!stepSound.isEmpty()) nbt.putString("StepSound", stepSound);
        if (!angrySound.isEmpty()) nbt.putString("AngrySound", angrySound);
        if (!getParticleFx().isEmpty()) nbt.putString("ParticleFx", getParticleFx());
        if (!net.fugginbeenus.notchcurrency.shop.SignStyles.NPC_DEFAULT.equals(getNamePlate())) nbt.putString("NamePlate", getNamePlate());
        if (!getTimedAnimation().isEmpty()) nbt.putString("TimedAnim", getTimedAnimation());
        if (getTimedEvery() > 0) nbt.putInt("TimedAnimEvery", getTimedEvery());
        if (!isTimedRandom()) nbt.putBoolean("TimedAnimRandom", false);
        if (!ambientSound.isEmpty()) nbt.putString("AmbientSound", ambientSound);
        if (ambientEvery > 0) nbt.putInt("AmbientEvery", ambientEvery);
        if (!ambientRandom) nbt.putBoolean("AmbientRandom", false);
        if (soundListMode != 0) nbt.putInt("SoundListMode", soundListMode);
        if (flyCeiling > 0) nbt.putInt("FlyCeiling", flyCeiling);
        nbt.putBoolean("Protected", protectedNpc);
        nbt.putBoolean("StatSilent", this.isSilent());
        nbt.putBoolean("StatGlowing", this.isCurrentlyGlowing());
        nbt.putBoolean("StatNoGravity", this.isNoGravity());
        nbt.putBoolean("StatNameVisible", this.isCustomNameVisible());
        nbt.putBoolean("StatDoors", opensDoors);
        nbt.putBoolean("StatLeashable", leashable);
        nbt.putBoolean("StatPushable", pushable);
        nbt.putBoolean("StatHostilePlayers", hostileToPlayers);
        nbt.putBoolean("StatFightsBack", fightsBack);
        nbt.putBoolean("StatInvisible", manualInvisible);
        nbt.putInt("StatRegen", regen);
        nbt.putInt("Visibility", visibility);
        nbt.putString("CustomRole", customRoleId);
        nbt.putString("FollowPlayer", followPlayerName);
        nbt.putBoolean("AvoidMonsters", avoidMonsters);
        nbt.putBoolean("WatchPlayers", watchPlayers);
        nbt.putBoolean("ProtectOwner", protectOwner);
        nbt.putBoolean("AttackMonsters", attackMonsters);
        nbt.putString("Faction", factionId);
        nbt.putBoolean("FactionBank", usesFactionBank);
        nbt.putLong("LoanLimit", loanLimit);
        nbt.putInt("LoanDays", loanDays);
        nbt.putInt("LoanInterest", loanInterest);
        nbt.putInt("ActionSweep", actionSweepVersion);
        nbt.putBoolean("FightRivalFactions", fightRivalFactions);
        nbt.putInt("StatMaxHealth", (int) Math.round(this.getAttributeValue(Attributes.MAX_HEALTH)));
        nbt.putInt("StatSpeedPct", (int) Math.round(this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 100));
        CompoundTag equip = new CompoundTag();
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            net.minecraft.world.item.ItemStack st = this.getItemBySlot(slot);
            if (!st.isEmpty()) equip.put(slot.getName(), net.fugginbeenus.notchcurrency.compat.StackData.writePortableStack(st));
        }
        nbt.put("Equip", equip);
    }

    public void readConfig(CompoundTag nbt) {
        try {
            role = NpcRole.valueOf(nbt.getString("Role"));
        } catch (IllegalArgumentException e) {
            role = NpcRole.NONE;
        }
        roleTarget = net.fugginbeenus.notchcurrency.compat.Nbt.hasUuid(nbt, "RoleTarget") ? net.fugginbeenus.notchcurrency.compat.Nbt.getUuid(nbt, "RoleTarget") : null;
        try {
            ownerType = OwnerType.valueOf(nbt.getString("OwnerType"));
        } catch (IllegalArgumentException e) {
            ownerType = OwnerType.PLAYER;
        }
        owner = net.fugginbeenus.notchcurrency.compat.Nbt.hasUuid(nbt, "Owner") ? net.fugginbeenus.notchcurrency.compat.Nbt.getUuid(nbt, "Owner") : null;
        ownerName = nbt.getString("OwnerName");
        if (nbt.contains("Model")) setModelId(nbt.getString("Model"));
        if (nbt.contains("SkinType")) setSkinType(nbt.getString("SkinType"));
        if (nbt.contains("SkinValue")) setSkinValue(nbt.getString("SkinValue"));
        if (nbt.contains("Slim")) setSlim(nbt.getBoolean("Slim"));
        setTalkBubble(nbt.getBoolean("TalkBubble"));
        if (nbt.contains("Scale")) setScale(nbt.getFloat("Scale"));
        setScaleY(nbt.contains("ScaleY") ? nbt.getFloat("ScaleY") : npcScale());
        setScaleZ(nbt.contains("ScaleZ") ? nbt.getFloat("ScaleZ") : npcScale());
        setTint(nbt.contains("Tint") ? nbt.getInt("Tint") : -1);
        if (nbt.contains("Alpha")) setAlpha(nbt.getFloat("Alpha"));
        if (nbt.contains("HitboxW")) setHitboxWidth(nbt.getFloat("HitboxW"));
        if (nbt.contains("HitboxH")) setHitboxHeight(nbt.getFloat("HitboxH"));
        setBossBar(nbt.getBoolean("BossBar"));
        if (nbt.contains("NameOffset")) setNameOffset(nbt.getFloat("NameOffset"));
        if (nbt.contains("BodyOffset")) setBodyOffset(nbt.getFloat("BodyOffset"));
        if (nbt.contains("Billboard")) setBillboard(nbt.getString("Billboard"));
        if (nbt.contains("NpcPose")) setNpcPose(nbt.getInt("NpcPose"));
        if (nbt.contains("PoseAnim")) setPoseAnim(nbt.getInt("PoseAnim"));
        if (nbt.contains("IdleAnim")) setIdleAnimation(nbt.getString("IdleAnim"));
        if (nbt.contains("CustomClip")) setCustomClip(nbt.getString("CustomClip"));
        if (nbt.contains("CustomPose")) {
            CompoundTag pose = nbt.getCompound("CustomPose");
            this.entityData.set(CUSTOM_POSE, pose);
            customPoseCache = unpackCustomPose(pose);
        }
        if (nbt.contains("Behavior")) {
            try {
                behavior = Behavior.valueOf(nbt.getString("Behavior"));
            } catch (IllegalArgumentException e) {
                behavior = Behavior.STATIONARY;
            }
        }
        if (nbt.contains("WanderRadius")) wanderRadius = Math.max(4, Math.min(64, nbt.getInt("WanderRadius")));
        if (nbt.contains("PatrolSpeed")) setPatrolSpeed(nbt.getFloat("PatrolSpeed"));
        if (nbt.contains("PatrolWait")) setPatrolWaitTicks(nbt.getInt("PatrolWait"));
        int[] home = net.fugginbeenus.notchcurrency.compat.Nbt.intArray(nbt, "Home");
        if (home.length == 3) homePos = new net.minecraft.core.BlockPos(home[0], home[1], home[2]);
        if (nbt.contains("Waypoints")) {
            waypoints.clear();
            net.minecraft.nbt.ListTag wps = nbt.getList("Waypoints", net.minecraft.nbt.Tag.TAG_INT_ARRAY);
            for (int i = 0; i < wps.size(); i++) {
                int[] wp = net.fugginbeenus.notchcurrency.compat.Nbt.intArray(wps, i);
                if (wp.length == 3) waypoints.add(new net.minecraft.core.BlockPos(wp[0], wp[1], wp[2]));
            }
        }
        if (nbt.contains("Dialogue")) {
            dialogue = net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree.fromNbt(nbt.getCompound("Dialogue"));
        }
        if (nbt.contains("Farewell")) farewellText = nbt.getString("Farewell");
        rawName = nbt.contains("RawName") ? nbt.getString("RawName") : "";
        textGen = -1;
        requiredPermission = nbt.contains("NeedsPermission") ? nbt.getString("NeedsPermission") : "";
        actions = net.fugginbeenus.notchcurrency.npc.action.NpcActions.fromNbt(
                nbt.contains("Actions") ? nbt.getCompound("Actions") : null);
        poseBeforeSchedule = nbt.contains("PoseBeforeSchedule") ? nbt.getInt("PoseBeforeSchedule") : -1;
        setSubtitle(nbt.getString("Subtitle"));
        setVoice(nbt.getString("Voice"));
        setVoicePitchPercent(nbt.contains("VoicePitch") ? nbt.getInt("VoicePitch") : 100);
        setHurtSoundId(nbt.getString("HurtSound"));
        setDeathSoundId(nbt.getString("DeathSound"));
        setStepSoundId(nbt.getString("StepSound"));
        setAngrySoundId(nbt.getString("AngrySound"));
        setParticleFx(nbt.getString("ParticleFx"));
        setNamePlate(nbt.getString("NamePlate"));
        setTimedAnimation(nbt.getString("TimedAnim"));
        setTimedEvery(nbt.contains("TimedAnimEvery") ? nbt.getInt("TimedAnimEvery") : 0);
        setTimedRandom(!nbt.contains("TimedAnimRandom") || nbt.getBoolean("TimedAnimRandom"));
        setAmbientSoundId(nbt.getString("AmbientSound"));
        setAmbientEvery(nbt.contains("AmbientEvery") ? nbt.getInt("AmbientEvery") : 0);
        setAmbientRandom(!nbt.contains("AmbientRandom") || nbt.getBoolean("AmbientRandom"));
        setSoundListMode(nbt.contains("SoundListMode") ? nbt.getInt("SoundListMode") : 0);
        setFlyCeiling(nbt.contains("FlyCeiling") ? nbt.getInt("FlyCeiling") : 0);
        setSchedule(nbt.contains("Schedule")
                ? net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule.fromNbt(nbt.getCompound("Schedule"))
                : new net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule());
        if (nbt.contains("DialogueMode")) {
            try {
                dialogueMode = DialogueMode.valueOf(nbt.getString("DialogueMode"));
            } catch (IllegalArgumentException e) {
                dialogueMode = DialogueMode.WINDOW;
            }
        }
        if (nbt.contains("Protected")) protectedNpc = nbt.getBoolean("Protected");
        if (nbt.contains("StatSilent")) this.setSilent(nbt.getBoolean("StatSilent"));
        if (nbt.contains("StatGlowing")) this.setGlowingTag(nbt.getBoolean("StatGlowing"));
        if (nbt.contains("StatNoGravity")) this.setNoGravity(nbt.getBoolean("StatNoGravity"));
        if (nbt.contains("StatNameVisible")) this.setCustomNameVisible(nbt.getBoolean("StatNameVisible"));
        if (nbt.contains("StatDoors")) setOpensDoors(nbt.getBoolean("StatDoors"));
        if (nbt.contains("StatLeashable")) leashable = nbt.getBoolean("StatLeashable");
        if (nbt.contains("StatPushable")) pushable = nbt.getBoolean("StatPushable");
        if (nbt.contains("StatHostilePlayers")) hostileToPlayers = nbt.getBoolean("StatHostilePlayers");
        if (nbt.contains("StatFightsBack")) fightsBack = nbt.getBoolean("StatFightsBack");
        if (nbt.contains("StatInvisible")) {
            manualInvisible = nbt.getBoolean("StatInvisible");
            this.setInvisible(manualInvisible);
        }
        if (nbt.contains("StatRegen")) setRegen(nbt.getInt("StatRegen"));
        if (nbt.contains("Visibility")) setVisibility(nbt.getInt("Visibility"));
        if (nbt.contains("CustomRole")) setCustomRoleId(nbt.getString("CustomRole"));
        if (nbt.contains("FollowPlayer")) setFollowPlayerName(nbt.getString("FollowPlayer"));
        if (nbt.contains("AvoidMonsters")) avoidMonsters = nbt.getBoolean("AvoidMonsters");
        if (nbt.contains("ProtectOwner")) protectOwner = nbt.getBoolean("ProtectOwner");
        if (nbt.contains("AttackMonsters")) attackMonsters = nbt.getBoolean("AttackMonsters");
        if (nbt.contains("Faction")) factionId = nbt.getString("Faction");
        usesFactionBank = nbt.getBoolean("FactionBank");
        loanLimit = nbt.contains("LoanLimit") ? nbt.getLong("LoanLimit") : -1;
        loanDays = nbt.contains("LoanDays") ? nbt.getInt("LoanDays") : -1;
        loanInterest = nbt.contains("LoanInterest") ? nbt.getInt("LoanInterest") : -1;
        actionSweepVersion = nbt.getInt("ActionSweep");
        if (nbt.contains("FightRivalFactions")) fightRivalFactions = nbt.getBoolean("FightRivalFactions");
        if (nbt.contains("WatchPlayers")) setWatchPlayers(nbt.getBoolean("WatchPlayers"));
        if (nbt.contains("StatMaxHealth")) {
            int hp = nbt.getInt("StatMaxHealth");
            int speedPct = nbt.contains("StatSpeedPct") ? nbt.getInt("StatSpeedPct") : 30;
            if (hp != (int) Math.round(this.getAttributeValue(Attributes.MAX_HEALTH))
                    || speedPct != (int) Math.round(this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 100)) {
                setBaseStats(hp, speedPct);
            }
        }
        if (nbt.contains("Equip")) {
            CompoundTag equip = nbt.getCompound("Equip");
            for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                String slotKey = slot.getName();
                if (equip.contains(slotKey)) {
                    this.setItemSlot(slot, net.fugginbeenus.notchcurrency.compat.StackData.readPortableStack(equip.getCompound(slotKey)));
                    this.setDropChance(slot, 1.0f);
                }
            }
        }
        applyBehaviorGoals();
    }

    public CompoundTag writeToItem() {
        CompoundTag tag = new CompoundTag();
        writeConfig(tag);
        if (this.hasCustomName() && this.getCustomName() != null) {
            tag.putString("Name", this.getCustomName().getString());
        }
        return tag;
    }

    public void readFromItem(CompoundTag tag) {
        readConfig(tag);
        loanTermsByAdmin = false;
        if (!rawName.isEmpty()) {
            this.setCustomName(net.fugginbeenus.notchcurrency.text.TextTags.parse(rawName));
            this.textGen = net.fugginbeenus.notchcurrency.text.TextTags.generation();
            if (!tag.contains("StatNameVisible")) this.setCustomNameVisible(true);
        } else if (tag.contains("Name")) {
            this.setCustomName(Component.literal(tag.getString("Name")));
            if (!tag.contains("StatNameVisible")) this.setCustomNameVisible(true);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

        //? if >=1.21.5 {
        /*controllers.add(new AnimationController<NotchNpcEntity>("main", 4, this::idlePredicate));
        *///?} else {
        controllers.add(new AnimationController<>(this, "main", 4, this::idlePredicate));
        //?}
    }

    //? if >=1.21.5 {
    /*private PlayState idlePredicate(AnimationTest<NotchNpcEntity> state) {
    *///?} else {
    private <E extends NotchNpcEntity> PlayState idlePredicate(AnimationState<E> state) {
    //?}
        String clip = chooseAnimation();
        if (clip == null) return PlayState.STOP;
        state.setAndContinue(net.fugginbeenus.notchcurrency.compat.Geo.loop(clip));
        return PlayState.CONTINUE;
    }

    @Nullable
    private String chooseAnimation() {
        int mode = getPoseAnim();
        if (mode == ANIM_STATUE) return null;

        var bundle = net.fugginbeenus.notchcurrency.npcmodel.NpcModelRegistry.forModelId(getModelId());

        if (bundle != null && bundle.idle().isEmpty()) return null;
        String idle = bundle != null ? bundle.idle() : IDLE_ANIM;

        if (this.walkAnimation.speed() > 0.02f) {
            if (bundle == null) return WALK_ANIM;
            return bundle.walk().isEmpty() ? idle : bundle.walk();
        }

        String chosen = getCustomClip();
        if (!chosen.isEmpty() && net.fugginbeenus.notchcurrency.compat.Geo.hasClip(chosen)) {
            return chosen;
        }

        if (mode != ANIM_LIVELY) return idle;
        if (!this.entityData.get(SETTLED)) return idle;

        java.util.List<String> specials = bundle != null && !bundle.special().isEmpty()
                ? bundle.special() : java.util.Arrays.asList(SPECIAL_ANIMS);
        if (specials.isEmpty()) return idle;

        int stagger = Math.floorMod(getUUID().hashCode(), FLOURISH_EVERY);
        int spot = Math.floorMod(this.tickCount + stagger, FLOURISH_EVERY);
        long window = Math.floorDiv((long) this.tickCount + stagger, FLOURISH_EVERY);
        int seed = Long.hashCode(window * 31L + getUUID().hashCode());
        if (bundle != null) {
            int roll = Math.floorMod(seed, specials.size());
            return spot < BUNDLE_SPECIAL_TICKS ? specials.get(roll) : idle;
        }
        int pick = applyPick(seed);
        if (pick < 0) return idle;
        return spot < SPECIAL_TICKS[pick] ? specials.get(pick) : idle;
    }

    private int applyPick(int seed) {
        int roll = Math.floorMod(seed, 100);
        if (roll < APPLY_BATTERIES_PCT) return 2;
        if (roll < APPLY_BATTERIES_PCT + APPLY_DOZE_PCT) return nobodyNear() ? 1 : -1;
        if (roll < APPLY_BATTERIES_PCT + APPLY_DOZE_PCT + APPLY_FLOURISH_PCT) return 0;
        return -1;
    }

    private boolean nobodyNear() {
        double rangeSq = APPLY_ALONE_RANGE * APPLY_ALONE_RANGE;
        for (net.minecraft.world.entity.player.Player p : this.level().players()) {
            if (!p.isSpectator() && p.distanceToSqr(this) < rangeSq) return false;
        }
        return true;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }
}
