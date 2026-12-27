package com.github.caster.solutions.y2026;

import com.github.caster.shared.BaseSolution2;
import com.github.caster.shared.Expectations;
import com.github.caster.shared.map.ResettableMap;
import lombok.val;

import java.util.concurrent.atomic.AtomicReference;

import static com.github.caster.shared.Expectations.expect;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE2;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE3;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE4;
import static com.github.caster.shared.input.InputLoader.InputType.INPUT;

public final class Day3 extends BaseSolution2 {

    @SuppressWarnings("unused") // used from BaseSolution2
    public static Expectations expectations() {
        return expect(EXAMPLE).toSolveTo(1).andPart(2).toSolveTo(1)
            .alsoExpect(EXAMPLE2).toSolveTo(2).andPart(2).toSolveTo(6)
            .alsoExpect(EXAMPLE3).toSolveTo(5).andPart(2).toSolveTo(5)
            .alsoExpect(EXAMPLE4).toSolveTo(30).andPart(2).toSolveTo(196)
            .alsoExpect(INPUT).toSolveTo(371).andPart(2).toSolveTo(1_907);
    }

    @Override
    protected long part1() {
        val mapRef = new AtomicReference<ResettableMap>();
        read.with(sections -> mapRef.set(sections.next().map()));

        val map = mapRef.get();
        if (map.numColumns != map.numRows) {
            throw new IllegalStateException("Map is not square");
        }
        val size = map.numRows;
        int squareCount = 0;
        for (int squareSize = 1; squareSize <= size; squareSize++) {
            for (int topLeftX = 0; topLeftX < size - squareSize; topLeftX++) {
                for (int topLeftY = 0; topLeftY < size - squareSize; topLeftY++) {
                    if (map.get(topLeftY, topLeftX) == '#'
                            && map.get(topLeftY, topLeftX + squareSize) == '#'
                            && map.get(topLeftY + squareSize, topLeftX) == '#'
                            && map.get(topLeftY + squareSize, topLeftX + squareSize) == '#') {
                        squareCount++;
                    }
                }
            }
        }
        return squareCount;
    }

    @Override
    protected long part2() {
        val mapRef = new AtomicReference<ResettableMap>();
        read.with(sections -> {
            if (read.inputType() != INPUT) {
                sections.next();
            }
            if (sections.hasNext()) {
                mapRef.set(sections.next().map());
            }
        });

        val map = mapRef.get();
        if (map.numColumns != map.numRows) {
            throw new IllegalStateException("Map is not square");
        }
        val size = map.numRows;
        int squareCount = 0;
        for (int squareSize = 1; squareSize <= size; squareSize++) {
            for (int topLeftX = 0; topLeftX < size - squareSize; topLeftX++) {
                for (int topLeftY = 0; topLeftY < size - squareSize; topLeftY++) {
                    for (int rotation = 0; rotation < squareSize; rotation++) {
                        if (map.get(topLeftY, topLeftX + rotation) == '#'
                                && map.get(topLeftY + rotation, topLeftX + squareSize) == '#'
                                && map.get(topLeftY + squareSize - rotation, topLeftX) == '#'
                                && map.get(topLeftY + squareSize, topLeftX + squareSize - rotation) == '#') {
                            squareCount++;
                        }
                    }
                }
            }
        }
        return squareCount;
    }

}
