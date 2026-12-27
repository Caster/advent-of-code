package com.github.caster.solutions.y2026;

import com.github.caster.shared.BaseSolution2;
import com.github.caster.shared.Expectations;
import com.github.caster.shared.map.ResettableMap;
import com.github.caster.shared.map.ResettableMap.Cell;
import lombok.With;
import lombok.val;

import java.util.stream.Stream;

import static com.github.caster.shared.Expectations.expect;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE2;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE3;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE4;
import static com.github.caster.shared.input.InputLoader.InputType.INPUT;
import static java.lang.Math.max;
import static java.util.stream.IntStream.range;

public final class Day3 extends BaseSolution2 {

    @SuppressWarnings("unused") // used from BaseSolution2
    public static Expectations expectations() {
        return expect(EXAMPLE).toSolveTo(1).andPart(2).toSolveTo(1)
            .alsoExpect(EXAMPLE2).toSolveTo(2).andPart(2).toSolveTo(6)
            .alsoExpect(EXAMPLE3).toSolveTo(5).andPart(2).toSolveTo(5)
            .alsoExpect(EXAMPLE4).toSolveTo(30).andPart(2).toSolveTo(196)
            .alsoExpect(INPUT).toSolveTo(371).andPart(2).toSolveTo(1_907);
    }

    private record Square(Cell topLeft, int size, @With int rotation) {

        Square(final Cell topLeft, final int size) {
            this(topLeft, size, 0);
        }

        static Stream<Square> streamUnrotatedOn(final ResettableMap map) {
            return map.stream().flatMap(cell ->
                range(1, map.numRows - max(cell.x(), cell.y()))
                    .mapToObj(squareSize -> new Square(cell, squareSize)));
        }

        boolean isOn(final ResettableMap map) {
            return map.get(topLeft.y(), topLeft.x() + rotation) == '#'
                && map.get(topLeft.y() + rotation, topLeft.x() + size) == '#'
                && map.get(topLeft.y() + size - rotation, topLeft.x()) == '#'
                && map.get(topLeft.y() + size, topLeft.x() + size - rotation) == '#';
        }

        Stream<Square> streamRotations() {
            return range(0, size).mapToObj(this::withRotation);
        }

    }

    @Override
    protected long part1() {
        val map = read.sections().findFirst().orElseThrow().map();
        return Square.streamUnrotatedOn(map)
            .filter(square -> square.isOn(map))
            .count();
    }

    @Override
    protected long part2() {
        val map = read.sections()
            .skip(read.inputType() == INPUT ? 0 : 1)
            .findFirst().orElseThrow()
            .map();
        return Square.streamUnrotatedOn(map)
            .flatMap(Square::streamRotations)
            .filter(square -> square.isOn(map))
            .count();
    }

}
