package traits

import java.io.InputStream

trait UserType extends Serializable{
  def typeName: String
  def create: AnyRef
  def clone(obj: AnyRef): AnyRef
  def parseValue(s: String): AnyRef
  def readValue(in: InputStream): AnyRef
  def getTypeComparator: Comparator
}
