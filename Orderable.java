public interface Orderable
{
    /**
     * Name of the item that can be ordered.
     */
    String getItemName();

    /**
     * Price of one unit of this item.
     */
    double getUnitPrice();
}
