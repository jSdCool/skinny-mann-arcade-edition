import processing.core.*;
import processing.data.*;
import java.util.ArrayList;
/**Turn 3D mode off button stage component
*/
public class SWoff3D extends StageComponent {

  public static final Identifier ID = new Identifier("3DoffSW");
  /**Load a 3D off switch from saved JOSN data
  @param data The JSON Object containing the switch point data
  */
  public SWoff3D(JSONObject data) {
    type="3DoffSW";
    x=data.getFloat("x");
    y=data.getFloat("y");
    boolean stage_3D = data.getBoolean("s3d");
    if (stage_3D) {
      z=data.getFloat("z");
    }
    if (!data.isNull("group")) {
      group=data.getInt("group");
    }
  }
  /**Place a new 3D off switch
  @param context The context for the placement
  */
  public SWoff3D(StageComponentPlacementContext context){
    type="3DoffSW";
    x = context.getX();
    y = context.getY();
    if(context.has3D()){
      z = context.getZ();
    }
  }
  /**Create a 3D off switch from serialized binarry data
  @param iterator The source of the data
  */
  public SWoff3D(SerialIterator iterator){
    deserial(iterator);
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
    part.setString("type", type);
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
    PVector pos = context.scaleCoord(x+group.xOffset, y+group.yOffset);
    Assets.draw3DSwitch2(pos.x, pos.y, context.scale(),context.render);
  }
  /**Render the 3D representation of this component.<br>
  NOTE: this method may be called more then once per frame
  @param context The the context for the render
  */
  @Override
  public void draw3D(StageComponentRenderContext context) {
    Group group=getGroup(context.getGroupProvider());
    if (!group.visable)
      return;
    Assets.draw3DSwitch2((x+group.xOffset), (y+group.yOffset), (z+group.zOffset), 0,context.render);//scale is unused here
    Collider3D playerHitBox = context.get3DPlayerHitbox();
    if (CollisionDetection.collide3D(playerHitBox,Collider3D.createBoxHitBox(x+group.xOffset-10,y+group.yOffset-10,z+group.zOffset-10,20,10,20))) {
      context.reset3DMovement();
      context.set3DMode(false);
      context.glitchEffect(1200);
      if(!context.inLevelCreator()){
        StatisticManager.getInstace().incrementDeactivated3D();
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
      if (x >= ((this.x+group.xOffset))-20 && x <= ((this.x+group.xOffset)) + 20 && y >= ((this.y+group.yOffset)) - 10 && y <= (this.y+group.yOffset)) {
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
  @Override
  public boolean colide(float x, float y, float z, boolean c,ContextBase.DynamicProvider<ArrayList<Group>> groupProvider) {
    Group group=getGroup(groupProvider);
    if (!group.visable)
      return false;
    if (c) {
      if (x >= ((this.x+group.xOffset))-20 && x <= ((this.x+group.xOffset)) + 20 && y >= ((this.y+group.yOffset)) - 10 && y <= (this.y+group.yOffset) && z >= ((this.z+group.zOffset)) - 10 && z <= (this.z+group.zOffset)) {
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
