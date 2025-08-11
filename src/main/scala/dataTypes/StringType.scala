package dataTypes

import traits.{Comparator, UserType}

import java.io.{InputStream, ObjectInputStream}

class StringType extends UserType{
  override def typeName: String = "String"

  override def create: String = ""

  override def clone(obj: AnyRef): String = String(obj.toString)

  override def parseValue(s: String): AnyRef = String(s)

  override def readValue(in: InputStream): String = {
    val objectInputStream = new ObjectInputStream(in)
    val obj = objectInputStream.read().asInstanceOf[String]
    objectInputStream.close()
    obj
  }

  override def getTypeComparator: Comparator = (obj1: AnyRef, obj2: AnyRef) => obj1.asInstanceOf[String].compareTo(obj2.asInstanceOf[String])
}
