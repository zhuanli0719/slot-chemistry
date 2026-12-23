import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

class Icon {
    public static void main(String[] args) throws Exception {
        String[] rows = {
            "................",
            ".bbbbbbbbbbbbbb.",
            ".b....wwww....b.",
            ".b.*...ww..+..b.",
            ".b....w..w....b.",
            ".b..+.w..w.*..b.",
            ".b...w....w...b.",
            ".b...w..aaw...b.",
            ".b..waaa.aaW..b.",
            ".b.wahaaaaaaW.b.",
            ".b.whaaattaaW.b.",
            ".b.wttttttttW.b.",
            ".b..WWWWWWWW..b.",
            ".b............b.",
            ".bbbbbbbbbbbbbb.",
            "................"};
        int[] palette = {0x142039,0x536081,0xe8ffff,0x89b9df,0xffbc31,0xff7454,0x28edcd,0x0aa6aa,0xffffff};
        final int scale = 32;
        int size = rows.length * scale;
        var image = new BufferedImage(size,size,BufferedImage.TYPE_INT_RGB);
        for (int x=0;x<size;x++) for(int y=0;y<size;y++)
            image.setRGB(x,y,palette[".bwW*+ath".indexOf(rows[y/scale].charAt(x/scale))]);
        ImageIO.write(image,"png",new File("src/main/resources/assets/slot_chemistry/icon.png"));
    }
}
