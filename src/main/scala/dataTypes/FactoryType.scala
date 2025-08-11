package dataTypes

import dataTypes.{Point2DType, StringType}
import traits.UserType

class FactoryType {
  def getTypeNameList: List[String] = {
    List("String", "Point2D")
  }

  def getBuilderByName(name: String): UserType = {
    name match {
      case "String" =>
        new StringType
      case "Point2D" =>
        new Point2DType
    }
  }
}
