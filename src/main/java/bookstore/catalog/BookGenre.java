package bookstore.catalog;

public enum BookGenre {
    PROGRAMMING("Lập trình & CNTT"),
    FICTION("Tiểu thuyết & Văn học"),
    SCIENCE("Khoa học & Tự nhiên"),
    BUSINESS("Kinh doanh & Quản trị"),
    HISTORY("Lịch sử & Xã hội");

    private final String displayName;

    BookGenre(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
