import processing.core.*;
import processing.data.*;
import java.util.ArrayList;
/**A portal stage component to allow the player to switch between stages
*/
public class Interdimentional_Portal extends StageComponent {

  public static final Identifier ID = new Identifier("interdimentional_Portal");
  
  float linkX, linkY, linkZ;
  int linkIndex;
  /**Load a portal from saved JOSN data.<br>
  Note: This is the primarry method for placement of prtals as well as loading.
  @param data The JSON Object containing the check point data
  */
  public Interdimentional_Portal(JSONObject data) {
    type="interdimentional Portal";
    x=data.getFloat("x");
    y=data.getFloat("y");
    linkX=data.getFloat("linkX");
    linkY=data.getFloat("linkY");
    linkIndex=data.getInt("link Index")-1;
    if (!data.isNull("z")) {
      z=data.getFloat("z");
    }
    if (!data.isNull("linkZ")) {
      linkZ=data.getFloat("linkZ");
    }
    if (!data.isNull("group")) {
      group=data.getInt("group");
    }
  }
  
  /**Create a portal from serialized binarry data
  @param iterator The source of the data
  */
  public Interdimentional_Portal(SerialIterator iterator){
    deserial(iterator);
    linkX = iterator.getFloat();
    linkY = iterator.getFloat();
    linkZ = iterator.getFloat();
    linkIndex = iterator.getInt();
  }
  
  /**Get a JSONObject representation of this component that can be saved to a file
  @param stage_3D Wether this stage is a 3D stage
  @return JSONObject representation of this object
  */
  public JSONObject save(boolean stage_3D) {
    JSONObject part=new JSONObject();
    part.setFloat("x", x);
    part.setFloat("y", y);
    if (stage_3D) {
      part.setFloat("z", z);
    }

    part.setFloat("linkZ", linkZ);//this used to be conditional on the destination stage being 3D, for simplicity this has been removed, it does not matter
    part.setString("type", type);
    part.setFloat("linkX", linkX);
    part.setFloat("linkY", linkY);
    part.setInt("link Index", linkIndex+1);
    part.setInt("group", group);
    return part;
  }

  /**Render the 2D representation of this component.<br>
  NOTE: this method may be called more then once per frame
  @param context The the context for the render
  */
  @Override
  public void draw(StageComponentRenderContext context) {
    Group group=getGroup(context.getGroupProvider());
    if (!group.visable) {
      return;
    }
    Collider2D playerHitBox = context.get2DPlayerHitbox();
    PVector pos = context.scaleCoord(x+group.xOffset, y+group.yOffset);
    Assets.drawPortal(pos.x, pos.y, context.scale(),context.render);
    //if the player is colliding with the portal
    if (CollisionDetection.collide2D(playerHitBox, Collider2D.createRectHitbox(x-25, y-50, 50, 100))) {
      //display the "Press E" text
      context.render.fill(255);
      context.render.textSize(context.scale(20));
      context.displayText("Press B",100);

      //if the E button is pressed
      if (context.usePressed()) {
        //send the player to the portal's destination
        context.resetUsedPressed();
        context.resetSelection();
        context.setStageIndex(linkIndex);
        //source.currentStageIndex=linkIndex;

        context.render.background(0);
        context.setPlayerPosition(linkX,linkY+48,linkZ);
        context.glitchEffect(850);
        
        if(!context.inLevelCreator()){
          StatisticManager.getInstace().incrementPortalsUsed();
        }
      }
    }
  }

  /**Render the 3D representation of this component.<br>
  NOTE: this method may be called more then once per frame
  @param context The context for the render
  */
  @Override
  public void draw3D(StageComponentRenderContext context) {
    Group group=getGroup(context.getGroupProvider());
    if (!group.visable)
      return;

    Collider3D playerHitbox = context.get3DPlayerHitbox();

    context.render.translate(0, 0, z);
    Assets.drawPortal((x+group.xOffset), (y+group.yOffset), 1,context.render);
    context.render.translate(0, 0, -z);
    if (CollisionDetection.collide3D(playerHitbox, Collider3D.createBoxHitBox(x-25, y-50, z-20, 50, 100, 20))) {
      context.render.fill(255);
      context.render.textSize(20);
      context.render.textSize(context.scale(20));
      context.displayText("Press B",100);//TODO make this text a global constant


      if (context.usePressed()) {
        context.resetUsedPressed();
        context.resetSelection();
        context.setStageIndex(linkIndex);

        context.render.background(0);
        context.setPlayerPosition(linkX,linkY+48,linkZ);
        context.glitchEffect(850);
        if(!context.inLevelCreator()){
          StatisticManager.getInstace().incrementPortalsUsed();
        }
      }
    }
  }

  /**used for mouse click detecteion
  @param x The x position of the mouse
  @param y The y position of the mouse
  @param c Check colliding with hitbox reghuardless of if the compoennt normally has collision during gameplay
  @return true if a collision is occoring
  */
  @Override
  public boolean colide(float x, float y, boolean c,ContextBase.DynamicProvider<ArrayList<Group>> groupProvider) {
    Group group=getGroup(groupProvider);
    if (!group.visable)
      return false;
    if (c) {
      if (x>(this.x+group.xOffset)-25&&x<(this.x+group.xOffset)+25&&y>(this.y+group.yOffset)-50&&y<(this.y+group.yOffset)+60) {
        return true;
      }
    }
    return false;
  }

  /**used for mouse click detecteion
  @param x The x position of the mouse
  @param y The y position of the mouse
  @param z The z position of the mouse
  @param c Check colliding with hitbox reghuardless of if the compoennt normally has collision during gameplay
  @return true if a collision is occoring
  */
  public boolean colide(float x, float y, float z, boolean c,ContextBase.DynamicProvider<ArrayList<Group>> groupProvider) {
    Group group=getGroup(groupProvider);
    if (!group.visable)
      return false;
    if (c) {
      if (x > (this.x+group.xOffset)-25 && x < (this.x+group.xOffset)+25 && y >(this.y+group.yOffset)-50 && y < (this.y+group.yOffset)+60 && z > (this.z+group.zOffset)-2 && z < (this.z+group.zOffset)+2) {
        return true;
      }
    }
    return false;
  }

  /**Get the 2D collision box for entitiy collisions
  @return 2D hitbox for this component or null for none
  */
  @Override
  public Collider2D getCollider2D(ContextBase.DynamicProvider<ArrayList<Group>> groupProvider){
    return null;
  }
  /**Get the 3D collision box for entitiy collisions
  @return 3D hitbox for this component or null for none
  */
  @Override
  public Collider3D getCollider3D(ContextBase.DynamicProvider<ArrayList<Group>> groupProvider){
    return null;
  }
  
  /**Convert this component to a byte representation that can be sent over the network or saved to a file.<br>
  @return This component as a binarry representation
  */
  @Override
  public SerializedData serialize() {
    SerializedData data = new SerializedData(id());
    serialize(data);
    data.addFloat(linkX);
    data.addFloat(linkY);
    data.addFloat(linkZ);
    data.addInt(linkIndex);
    return data;
  }
  
  /**Get the id of this objet
  @return The Identifier representing this object
  */
  @Override
  public Identifier id() {
    return ID;
  }
}
