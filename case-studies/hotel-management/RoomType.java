/**
 * What a guest actually buys. Nobody books "room 302" - they book a Deluxe King.
 * Rooms of one type are interchangeable, and that single word is why availability
 * is a COUNT and not a search.
 */
public record RoomType(String code, String label, int baseRateInPaise, int maxOccupancy) { }
