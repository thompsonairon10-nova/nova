import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;
class AvatarFrames {
 public static void main(String[] args) throws Exception {
  for(String name:args){
   try(var stream=ImageIO.createImageInputStream(new File(name))){
    var reader=ImageIO.getImageReaders(stream).next();
    reader.setInput(stream);
    int frames=reader.getNumImages(true);
    var hashes=new HashSet<Integer>();
    for(int i=0;i<frames;i++){
     var frame=reader.read(i);
     hashes.add(Arrays.hashCode(frame.getRGB(0,0,frame.getWidth(),frame.getHeight(),null,0,frame.getWidth())));
    }
    System.out.println(name+" frames="+frames+" distinct="+hashes.size());
    if(hashes.size()<2)throw new AssertionError("static clip");
    reader.dispose();
   }
  }
 }
}
