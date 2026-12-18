package org.djunits.quantity;

import org.djunits.quantity.def.AbstractReference;
import org.djunits.quantity.def.ComparableAbsQuantity;
import org.djunits.quantity.def.Quantity;

/**
 * Position is the absolute equivalent of Length, and can, e.g., represent an absolute offset relative to a defined origin.
 * <p>
 * Copyright (c) 2025-2026 Delft University of Technology, Jaffalaan 5, 2628 BX Delft, the Netherlands. All rights reserved. See
 * for project information <a href="https://djunits.org" target="_blank">https://djunits.org</a>. The DJUNITS project is
 * distributed under a <a href="https://djunits.org/docs/license.html" target="_blank">three-clause BSD-style license</a>.
 * @author Alexander Verbraeck
 */
public class Position extends ComparableAbsQuantity<Position, Length, Position.Reference>
{
    /** */
    private static final long serialVersionUID = 600L;

    /**
     * Instantiate a Position quantity with an SI or base value, or a value expressed in a unit, and a reference point.
     * @param value the length value, either expressed in the SI unit, or in the provided unit, relative to the reference point
     * @param unit the length display unit or unit
     * @param reference the reference point of this position
     * @param useSi when true, value is taken as the SI value; when false, value is expressed in the unit
     */
    public Position(final double value, final Length.Unit unit, final Reference reference, final boolean useSi)
    {
        super(new Length(value, unit, useSi), reference);
    }

    /**
     * Instantiate a Position quantity with a value expressed in a unit, and a reference point.
     * @param value the length value in the provided unit, relative to the reference point
     * @param unit the length unit
     * @param reference the reference point of this position
     */
    public Position(final double value, final Length.Unit unit, final Reference reference)
    {
        this(value, unit, reference, false);
    }

    /**
     * Instantiate a Position instance based on an length and a reference point.
     * @param length the length, relative to the reference point
     * @param reference the reference point of this position
     */
    public Position(final Length length, final Reference reference)
    {
        super(length, reference);
    }

    /**
     * Return a Position instance based on an SI value and a reference point.
     * @param si the length si value, relative to the reference point
     * @param reference the reference point of this position
     * @return the Position instance based on an SI value
     */
    public static Position ofSi(final double si, final Reference reference)
    {
        return new Position(si, Length.Unit.SI, reference, true);
    }

    /**
     * Return a Position instance based on an SI value and a reference point.
     * @param si the length si value, relative to the reference point
     * @param displayUnit the display unit to use
     * @param reference the reference point of this position
     * @return the Position instance based on an SI value
     */
    public static Position ofSi(final double si, final Length.Unit displayUnit, final Reference reference)
    {
        return new Position(si, displayUnit, reference, true);
    }

    @Override
    public Position instantiate(final Length length, final Reference reference)
    {
        return new Position(length, reference);
    }

    /**
     * Returns a Position representation of a textual representation of a value with a unit. The String representation that can
     * be parsed is the double value in the unit, followed by a localized or English abbreviation of the unit. Spaces are
     * allowed, but not required, between the value and the unit.
     * @param text the textual representation to parse into a Position
     * @param reference the reference point of this position
     * @return the Scalar representation of the value in its unit
     * @throws IllegalArgumentException when the text cannot be parsed
     * @throws NullPointerException when the text argument is null
     */
    public static Position valueOf(final String text, final Reference reference)
    {
        return new Position(Quantity.valueOf(text, Length.ZERO), reference);
    }

    /**
     * Returns a Position based on a value expressed in the unit, which can be localized.
     * @param valueInUnit the value, expressed in the unit
     * @param unit the unit in which the value is expressed
     * @param reference the reference point of this position
     * @return the Scalar representation of the value in its unit
     * @throws NullPointerException when the unit is null
     */
    public static Position of(final double valueInUnit, final Length.Unit unit, final Reference reference)
    {
        return new Position(Length.of(valueInUnit, unit), reference);
    }

    /**
     * Returns a Position based on a value and the textual representation of the unit, which can be localized.
     * @param valueInUnit the value, expressed in the unit as given by unitString
     * @param unitString the textual representation of the unit
     * @param reference the reference point of this position
     * @return the Scalar representation of the value in its unit
     * @throws IllegalArgumentException when the unit cannot be parsed or is incorrect
     * @throws NullPointerException when the unitString argument is null
     */
    public static Position of(final double valueInUnit, final String unitString, final Reference reference)
    {
        return new Position(Quantity.of(valueInUnit, unitString, Length.ZERO), reference);
    }

    @Override
    public Length subtract(final Position other)
    {
        var otherRef = other.relativeTo(getReference());
        return Length.ofSi(si() - otherRef.si(), getQuantity().getDisplayUnit());
    }

    @Override
    public Position add(final Length other)
    {
        return new Position(Length.ofSi(si() + other.si(), getQuantity().getDisplayUnit()), getReference());
    }

    @Override
    public Position subtract(final Length other)
    {
        return new Position(Length.ofSi(si() - other.si(), getQuantity().getDisplayUnit()), getReference());
    }

    /**
     * The reference class to define a reference point for the position. No references have been defined yet, since there is no
     * "natural" origin for a position that we can include here. User-defined origins van be easily added and used.
     */
    public static final class Reference extends AbstractReference<Reference, Position, Length>
    {
        /**
         * Define a new reference point for the position.
         * @param id the id
         * @param name the name or explanation
         * @param offset the offset w.r.t. the offsetReference
         * @param offsetReference the reference to which the offset is relative
         */
        public Reference(final String id, final String name, final Length offset, final Reference offsetReference)
        {
            super(id, name, offset, offsetReference);
        }

        /**
         * Define a new reference point for the position.
         * @param id the id
         * @param name the name or explanation
         */
        public Reference(final String id, final String name)
        {
            this(id, name, Length.ZERO, null);
        }

        /**
         * Define a new reference point for the position.
         * @param id the id
         * @param name the name or explanation
         * @param offset the offset w.r.t. the offsetReference
         * @param offsetReference the reference to which the offset is relative
         */
        public static void add(final String id, final String name, final Length offset, final Reference offsetReference)
        {
            new Reference(id, name, offset, offsetReference);
        }

        /**
         * Define a new reference point for the position.
         * @param id the id
         * @param name the name or explanation
         */
        public static void add(final String id, final String name)
        {
            new Reference(id, name);
        }

        /**
         * Get a reference point for the position, based on its id. Return null when the id could not be found.
         * @param id the id
         * @return the Position.Reference object
         */
        public static Reference get(final String id)
        {
            return AbstractReference.get(Position.Reference.class, id);
        }

        @Override
        public Position instantiate(final Length length)
        {
            return new Position(length, this);
        }
    }
}
