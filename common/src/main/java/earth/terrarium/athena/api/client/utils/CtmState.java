package earth.terrarium.athena.api.client.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NonNull;

import java.util.Locale;

public record CtmState(
        boolean up, boolean down,
        boolean left, boolean right,
        boolean upLeft, boolean upRight,
        boolean downLeft, boolean downRight
) {

    public static final CtmState ALL_TRUE = new CtmState(true, true, true, true, true, true, true, true);
    public static final CtmState ALL_FALSE = new CtmState(false, false, false, false, false, false, false, false);

    /// @deprecated Use {@link #from(AppearanceAndTintGetter, BlockState, BlockPos, Direction, BlockingMode, ConnectionCheck)} instead.
    @Deprecated
    @ApiStatus.ScheduledForRemoval(inVersion = "26.4")
    public static CtmState from(AppearanceAndTintGetter level, BlockState state, BlockPos pos, Direction direction, ConnectionCheck check) {
        return from(level, state, pos, direction, BlockingMode.IGNORE, check);
    }

    public static CtmState from(AppearanceAndTintGetter level, BlockState state, BlockPos pos, Direction direction, BlockingMode mode, ConnectionCheck checker) {
        final BlockPos upPos = AthenaUtils.getFacingPos(pos, direction, AthenaUtils.UrMom.UP);
        final BlockPos downPos = AthenaUtils.getFacingPos(pos, direction, AthenaUtils.UrMom.DOWN);

        final boolean up = mode.check(checker, level, state, pos, upPos, direction);
        final boolean down = mode.check(checker, level, state, pos, downPos, direction);
        final boolean left = mode.check(checker, level, state, pos, AthenaUtils.getFacingPos(pos, direction, AthenaUtils.UrMom.LEFT), direction);
        final boolean right = mode.check(checker, level, state, pos, AthenaUtils.getFacingPos(pos, direction, AthenaUtils.UrMom.RIGHT), direction);

        final boolean upLeft = mode.check(checker, level, state, pos, AthenaUtils.getFacingPos(upPos, direction, AthenaUtils.UrMom.LEFT), direction);
        final boolean upRight = mode.check(checker, level, state, pos, AthenaUtils.getFacingPos(upPos, direction, AthenaUtils.UrMom.RIGHT), direction);
        final boolean downLeft = mode.check(checker, level, state, pos, AthenaUtils.getFacingPos(downPos, direction, AthenaUtils.UrMom.LEFT), direction);
        final boolean downRight = mode.check(checker, level, state, pos, AthenaUtils.getFacingPos(downPos, direction, AthenaUtils.UrMom.RIGHT), direction);

        return new CtmState(up, down, left, right, upLeft, upRight, downLeft, downRight);
    }

    public boolean allTrue() {
        return up && down && right && left && upRight && upLeft && downRight && downLeft;
    }

    @FunctionalInterface
    public interface ConnectionCheck {
        boolean test(BlockPos pos, BlockState state, BlockState appearanceState);

        /// @deprecated Use {@link BlockingMode#check(ConnectionCheck, AppearanceAndTintGetter, BlockState, BlockPos, BlockPos, Direction)} instead.
        @Deprecated
        @ApiStatus.ScheduledForRemoval(inVersion = "26.4")
        static boolean test(ConnectionCheck check, AppearanceAndTintGetter level, BlockState fromState, BlockPos fromPos, BlockPos pos, Direction direction) {
            return BlockingMode.IGNORE.check(check, level, fromState, fromPos, pos, direction);
        }
    }

    public enum BlockingMode implements StringRepresentable {
        /// Ignores the block in front of the current block when checking for connections.
        /// This means that no matter what if there is a block there blocks around it will try to connect if their own conditions are met.
        IGNORE,
        /// Checks the block in front of the current block when checking for connections.
        /// This means that if there is a block in front of the current block, blocks around it will only connect if their own conditions are met
        /// and the block in front of the current block does not connect to the block in front of the block being checked.
        OCCUPIED,
        ;

        public static final EnumCodec<BlockingMode> CODEC = StringRepresentable.fromEnum(BlockingMode::values);

        public boolean check(ConnectionCheck check, AppearanceAndTintGetter level, BlockState fromState, BlockPos fromPos, BlockPos pos, Direction direction) {
            if (this == IGNORE) {
                var query = level.query(pos, direction, fromState, fromPos);
                return !query.appearance().isAir() && check.test(pos, query.state(), query.appearance());
            } else if (this == OCCUPIED) {
                var query = level.query(pos, direction, fromState, fromPos);
                if (query.appearance().isAir()) return false;

                var frontPos = pos.relative(direction);
                var frontQuery = level.query(frontPos, direction, query.state(), fromPos);
                if (frontQuery.appearance().isAir()) return check.test(pos, query.state(), query.appearance());

                return check.test(pos, query.state(), query.appearance()) && !check.test(frontPos, frontQuery.state(), frontQuery.appearance());
            }
            return false;
        }

        @Override
        public @NonNull String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}