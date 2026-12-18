package org.djunits.quantity;

import org.djunits.quantity.Direction.Reference;
import org.djunits.quantity.def.AbsQuantity;
import org.djunits.quantity.def.AbstractReference;
import org.djunits.quantity.def.Quantity;

/**
 * Direction is the absolute equivalent of Angle, and can, e.g., represent an angle relative to a defined "zero" angle such as
 * NORTH or EAST. The relative operations such as gt, lt, eq and ne are not available in the Direction class.
 * <p>
 * Copyright (c) 2025-2026 Delft University of Technology, Jaffalaan 5, 2628 BX Delft, the Netherlands. All rights reserved. See
 * for project information <a href="https://djunits.org" target="_blank">https://djunits.org</a>. The DJUNITS project is
 * distributed under a <a href="https://djunits.org/docs/license.html" target="_blank">three-clause BSD-style license</a>.
 * @author Alexander Verbraeck
 */
public class Direction extends AbsQuantity<Direction, Angle, Reference>
{
    /** */
    private static final long serialVersionUID = 600L;

    /**
     * Instantiate a Direction quantity with an SI or base value, or a value expressed in a unit, and a reference point.
     * @param value the angle value, either expressed in the SI unit, or in the provided unit, relative to the reference point
     * @param unit the angle display unit or unit
     * @param reference the reference point of this direction
     * @param useSi when true, value is taken as the SI value; when false, value is expressed in the unit
     */
    public Direction(final double value, final Angle.Unit unit, final Reference reference, final boolean useSi)
    {
        super(new Angle(value, unit, useSi), reference);
    }

    /**
     * Instantiate a Direction quantity with a value expressed in a unit, and a reference point.
     * @param value the angle value in the provided unit, relative to the reference point
     * @param unit the angle unit
     * @param reference the reference point of this direction
     */
    public Direction(final double value, final Angle.Unit unit, final Reference reference)
    {
        this(value, unit, reference, false);
    }

    /**
     * Instantiate a Direction instance based on an angle and a reference point.
     * @param angle the angle, relative to the reference point
     * @param reference the reference point of this direction
     */
    public Direction(final Angle angle, final Reference reference)
    {
        super(angle, reference);
    }

    /**
     * Return a Direction instance based on an SI value and a reference point.
     * @param si the angle si value, relative to the reference point
     * @param reference the reference point of this direction
     * @return the Direction instance based on an SI value
     */
    public static Direction ofSi(final double si, final Reference reference)
    {
        return new Direction(si, Angle.Unit.SI, reference, true);
    }

    /**
     * Return a Direction instance based on an SI value and a reference point.
     * @param si the angle si value, relative to the reference point
     * @param displayUnit the display unit to use
     * @param reference the reference point of this direction
     * @return the Direction instance based on an SI value
     */
    public static Direction ofSi(final double si, final Angle.Unit displayUnit, final Reference reference)
    {
        return new Direction(si, displayUnit, reference, true);
    }

    @Override
    public Direction instantiate(final Angle angle, final Reference reference)
    {
        return new Direction(angle, reference);
    }

    /**
     * Returns a Direction representation of a textual representation of a value with a unit. The String representation that can
     * be parsed is the double value in the unit, followed by a localized or English abbreviation of the unit. Spaces are
     * allowed, but not required, between the value and the unit.
     * @param text the textual representation to parse into a Direction
     * @param reference the reference point of this direction
     * @return the Scalar representation of the value in its unit
     * @throws IllegalArgumentException when the text cannot be parsed
     * @throws NullPointerException when the text argument is null
     */
    public static Direction valueOf(final String text, final Reference reference)
    {
        return new Direction(Quantity.valueOf(text, Angle.ZERO), reference);
    }

    /**
     * Returns a Direction based on a value expressed in the unit, which can be localized.
     * @param valueInUnit the value, expressed in the unit
     * @param unit the unit in which the value is expressed
     * @param reference the reference point of this direction
     * @return the Scalar representation of the value in its unit
     * @throws NullPointerException when the unit is null
     */
    public static Direction of(final double valueInUnit, final Angle.Unit unit, final Reference reference)
    {
        return new Direction(Angle.of(valueInUnit, unit), reference);
    }

    /**
     * Returns a Direction based on a value and the textual representation of the unit, which can be localized.
     * @param valueInUnit the value, expressed in the unit as given by unitString
     * @param unitString the textual representation of the unit
     * @param reference the reference point of this direction
     * @return the Scalar representation of the value in its unit
     * @throws IllegalArgumentException when the unit cannot be parsed or is incorrect
     * @throws NullPointerException when the unitString argument is null
     */
    public static Direction of(final double valueInUnit, final String unitString, final Reference reference)
    {
        return new Direction(Quantity.of(valueInUnit, unitString, Angle.ZERO), reference);
    }

    @Override
    public Angle subtract(final Direction other)
    {
        var otherRef = other.relativeTo(getReference());
        return Angle.ofSi(si() - otherRef.si(), getQuantity().getDisplayUnit());
    }

    @Override
    public Direction add(final Angle other)
    {
        return new Direction(Angle.ofSi(si() + other.si(), getQuantity().getDisplayUnit()), getReference());
    }

    @Override
    public Direction subtract(final Angle other)
    {
        return new Direction(Angle.ofSi(si() - other.si(), getQuantity().getDisplayUnit()), getReference());
    }

    /**
     * The reference class to define a reference point for the direction.
     */
    public static final class Reference extends AbstractReference<Reference, Direction, Angle>
    {
        /** East is zero. */
        public static final Reference EAST = new Reference("EAST", "East = 0 degrees (counter-clockwise)", Angle.ZERO, null);

        /** North is zero. */
        public static final Reference NORTH =
                new Reference("NORTH", "North = 0 degrees (counter-clockwise)", Angle.HALF_PI, EAST);

        /**
         * Define a new reference point for the direction.
         * @param id the id
         * @param name the name or explanation
         * @param offset the offset w.r.t. the offsetReference
         * @param offsetReference the reference to which the offset is relative
         */
        public Reference(final String id, final String name, final Angle offset, final Reference offsetReference)
        {
            super(id, name, offset, offsetReference);
        }

        /**
         * Define a new reference point for the direction.
         * @param id the id
         * @param name the name or explanation
         * @param offset the offset w.r.t. EAST
         */
        public Reference(final String id, final String name, final Angle offset)
        {
            this(id, name, offset, EAST);
        }

        /**
         * Define a new reference point for the direction.
         * @param id the id
         * @param name the name or explanation
         * @param offset the offset w.r.t. offsetReference
         * @param offsetReference the reference to which the offset is relative
         */
        public static void add(final String id, final String name, final Angle offset, final Reference offsetReference)
        {
            new Reference(id, name, offset, offsetReference);
        }

        /**
         * Define a new reference point for the direction.
         * @param id the id
         * @param name the name or explanation
         * @param offset the offset w.r.t. EAST
         */
        public static void add(final String id, final String name, final Angle offset)
        {
            new Reference(id, name, offset);
        }

        /**
         * Get a reference point for the direction, based on its id. Return null when the id could not be found.
         * @param id the id
         * @return the Direction.Reference object
         */
        public static Reference get(final String id)
        {
            return AbstractReference.get(Direction.Reference.class, id);
        }

        @Override
        public Direction instantiate(final Angle angle)
        {
            return new Direction(angle, this);
        }
    }
}
