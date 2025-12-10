package currency.converter.all.currency.exchange.rate.Model;

public class CountryCurrency {
    int countryImage;
    String countryCode;
    String countryName;
    String countryCurrencyName;
    String countryCurrencySign;
    boolean isFavourite;
    boolean isCrypto;
    String exchangeDetails;
    int countryId;
    private String convertedValue = "—";

    public CountryCurrency() {
    }


    public CountryCurrency( int countryImage,String countryCode, String countryName, String countryCurrencySign) {
        this.countryCode = countryCode;
        this.countryImage = countryImage;
        this.countryName = countryName;
        this.countryCurrencySign = countryCurrencySign;
    }

    public CountryCurrency(String countryCode, String countryName, int countryImage) {
        this.countryCode = countryCode;
        this.countryName = countryName;
        this.countryImage = countryImage;
    }

    public CountryCurrency(int countryImage, String countryCode, String countryName, String countryCurrencyName, String countryCurrencySign, boolean isFavourite, boolean isCrypto) {
        this.countryImage = countryImage;
        this.countryCode = countryCode;
        this.countryName = countryName;
        this.countryCurrencyName = countryCurrencyName;
        this.countryCurrencySign = countryCurrencySign;
        this.isFavourite = isFavourite;
        this.isCrypto = isCrypto;
    }

    public String getExchangeDetails() {
        return exchangeDetails;
    }

    public void setExchangeDetails(String exchangeDetails) {
        this.exchangeDetails = exchangeDetails;
    }

    public int getCountryId() {
        return countryId;
    }

    public void setCountryId(int countryId) {
        this.countryId = countryId;
    }

    public int getCountryImage() {
        return countryImage;
    }

    public void setCountryImage(int countryImage) {
        this.countryImage = countryImage;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getCountryCurrencyName() {
        return countryCurrencyName;
    }

    public void setCountryCurrencyName(String countryCurrencyName) {
        this.countryCurrencyName = countryCurrencyName;
    }

    public String getCountryCurrencySign() {
        return countryCurrencySign;
    }

    public void setCountryCurrencySign(String countryCurrencySign) {
        this.countryCurrencySign = countryCurrencySign;
    }

    public boolean isFavourite() {
        return isFavourite;
    }

    public void setFavourite(boolean favourite) {
        isFavourite = favourite;
    }

    public boolean isCrypto() {
        return isCrypto;
    }

    public void setCrypto(boolean crypto) {
        isCrypto = crypto;
    }

    public static String getSymbolFromCode(String code) {
        try {
            java.util.Currency currency = java.util.Currency.getInstance(code);
            return currency.getSymbol();
        } catch (Exception e) {
            return code;
        }
    }
    public String getConvertedValue() { return convertedValue; }
    public void setConvertedValue(String convertedValue) { this.convertedValue = convertedValue; }
}
