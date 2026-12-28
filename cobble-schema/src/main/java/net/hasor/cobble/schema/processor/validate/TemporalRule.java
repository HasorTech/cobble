/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import net.hasor.cobble.schema.struct.Constraint;

/** Compare a local date, time or date-time at its own precision, and timestamps on the timeline. */
final class TemporalRule implements Validator {
    private final Clock clock;

    TemporalRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void validate(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof Boolean required)) {
            throw new IllegalArgumentException("Invalid constraint " + name + ": " + argument);
        }
        if (!required || value == null) {
            return;
        }
        int order;
        try {
            order = compare(value, ZonedDateTime.now(clock));
        } catch (DateTimeException | ArithmeticException | NumberFormatException e) {
            ctx.reject(name, "Expected a date, time or timestamp");
            return;
        }
        boolean accepted = switch (name) {
            case "past" -> order < 0;
            case "pastOrPresent" -> order <= 0;
            case "future" -> order > 0;
            case "futureOrPresent" -> order >= 0;
            default -> throw new IllegalArgumentException("Unknown temporal constraint " + name);
        };
        if (!accepted) {
            ctx.reject(name, "Expected {0} value", name);
        }
    }

    private int compare(Object value, ZonedDateTime now) {
        if (value instanceof Number n) {
            long millis = new BigDecimal(n.toString()).longValueExact();
            return Instant.ofEpochMilli(millis).compareTo(now.toInstant());
        }
        String text = value.toString();
        if (text.indexOf('T') >= 0 || text.indexOf('t') >= 0) {
            TemporalAccessor dateTime = DateTimeFormatter.ISO_DATE_TIME.parseBest(text, Instant::from, LocalDateTime::from);
            return dateTime instanceof Instant instant ? instant.compareTo(now.toInstant()) : LocalDateTime.from(dateTime).compareTo(now.toLocalDateTime());
        }
        if (text.indexOf(':') >= 0) {
            TemporalAccessor time = DateTimeFormatter.ISO_TIME.parseBest(text, OffsetTime::from, LocalTime::from);
            if (time instanceof OffsetTime offset) {
                return offset.toLocalTime().compareTo(now.withZoneSameInstant(offset.getOffset()).toLocalTime());
            }
            return LocalTime.from(time).compareTo(now.toLocalTime());
        }
        return LocalDate.parse(text).compareTo(now.toLocalDate());
    }
}
