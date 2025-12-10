package currency.converter.all.currency.exchange.rate.Model;

public class AllCurrencyListModel {
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ITEM = 1;

    private int type;
    private String header;
    private CountryCurrency currency;
    public AllCurrencyListModel(String header) {
        this.type = TYPE_HEADER;
        this.header = header;
    }

    public AllCurrencyListModel(CountryCurrency currency) {
        this.type = TYPE_ITEM;
        this.currency = currency;
    }

    public int getType() {
        return type;
    }

    public String getHeader() {
        return header;
    }

    public CountryCurrency getCurrency() {
        return currency;
    }
}
