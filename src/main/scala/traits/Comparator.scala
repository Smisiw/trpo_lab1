package traits

trait Comparator extends Serializable{
  def compare(obj1: AnyRef, obj2: AnyRef): Int
}
