package com.github.caster.solutions.y2026;

import com.github.caster.shared.BaseSolution2;
import com.github.caster.shared.Expectations;

import java.util.Comparator;
import java.util.Map;

import static com.github.caster.shared.Expectations.expect;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE;
import static com.github.caster.shared.input.InputLoader.InputType.INPUT;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.reverseOrder;
import static java.util.Map.Entry.comparingByValue;
import static java.util.function.UnaryOperator.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

public final class Day1 extends BaseSolution2 {

    @SuppressWarnings("unused") // used from BaseSolution2
    public static Expectations expectations() {
        return expect(EXAMPLE).toSolveTo(186_276).andPart(2).toSolveTo(193_050)
            .alsoExpect(INPUT).toSolveTo(39_288_496).andPart(2).toSolveTo(102_181_716);
    }

    @Override
    protected long part1() {
        return findFirstThreeByOccurrenceAndMultiplyValues(reverseOrder());
    }

    private long findFirstThreeByOccurrenceAndMultiplyValues(Comparator<Long> comparator) {
        return read.lines()
            .map(Long::valueOf)
            .collect(groupingBy(identity(), counting()))
            .entrySet().stream()
            .sorted(comparingByValue(comparator))
            .limit(3)
            .mapToLong(Map.Entry::getKey)
            .reduce(1, Math::multiplyExact);
    }

    @Override
    protected long part2() {
        return findFirstThreeByOccurrenceAndMultiplyValues(naturalOrder());
    }

}
