package currency.converter.all.currency.exchange.rate.Model;

public class GraphRatesModel {
    public String date;
    public double rate;
    public double change;

    public GraphRatesModel(String date, double rate, double change) {
        this.date = date;
        this.rate = rate;
        this.change = change;
    }
}
