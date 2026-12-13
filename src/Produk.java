public class Produk {
    private String kodeBarang;
    private String namaBarang;
    private int harga;
    private int stok;

    public Produk(String kodeBarang, String namaBarang, int harga, int stok) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
    }

    public String getKodeBarang() { return kodeBarang; }
    public String getNamaBarang() { return namaBarang; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }
}