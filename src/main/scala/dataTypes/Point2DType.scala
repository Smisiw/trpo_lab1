package dataTypes

import exceptions.WrongDataInputFormat
import traits.{Comparator, UserType}

import java.io.InputStream

class Point2DType extends UserType {

  override def typeName: String = "Point2D"

  override def create: Point2D = Point2D(0, 0)

  override def clone(obj: AnyRef): Point2D = Point2D(obj.asInstanceOf[Point2D].x, obj.asInstanceOf[Point2D].y)

  override def parseValue(s: String): AnyRef = {
    try {
      val parts = s.stripPrefix("(").stripSuffix(")").split(",").map(_.trim)
      Point2D(parts(0).toDouble, parts(1).toDouble)
    } catch
      case e: Exception =>
        throw new WrongDataInputFormat("Данные должны быть представленны в виде пары значений, разделенных запятой, например (0, 0)")
  }

  override def readValue(is: InputStream): AnyRef = {
    val in = new java.io.ObjectInputStream(is)
    val obj = in.readObject().asInstanceOf[Point2D]
    in.close()
    obj
  }

  override def getTypeComparator: Comparator = (obj1: AnyRef, obj2: AnyRef) => obj1.asInstanceOf[Point2D].distance.compareTo(obj2.asInstanceOf[Point2D].distance)
}
