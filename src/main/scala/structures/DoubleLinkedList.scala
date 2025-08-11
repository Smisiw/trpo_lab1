package structures

import traits.{DoWith, UserType}

import java.io.{FileInputStream, FileOutputStream, IOException, ObjectInputStream, ObjectOutputStream}

class DoubleLinkedList(var userType: UserType) extends Serializable{
  private class Node(var value: AnyRef, var prev: Node, var next: Node) extends Serializable
  private var head: Node = null
  private var tail: Node = null
  private var size: Int = 0

  def add(value: AnyRef): Unit = {
    linkLast(value)
  }

  def add(index: Int, value: AnyRef): Unit = {
    checkPositionIndex(index)
    if (index == size) {
      linkLast(value)
    } else {
      linkBefore(value, getNode(index))
    }
  }

  def get(index: Int): AnyRef = {
    checkElementIndex(index)
    getNode(index).value
  }

  def remove(index: Int): AnyRef = {
    checkElementIndex(index)
    unlink(getNode(index))
  }

  def forEach(func: DoWith): Unit = {
    var current = head
    while (current != null) {
      func.doWith(current.value)
      current = current.next
    }
  }

  def sort(): Unit = {
    head = mergeSort(head)
    var current = head
    while (current != null) {
      if (current.next == null) tail = current
      current = current.next
    }
  }

  def save(filename: String): Unit = {
    try {
      val outputStream: ObjectOutputStream = new ObjectOutputStream(new FileOutputStream(filename))
      outputStream.writeObject(this)
      outputStream.close()
    } catch {
      case i: IOException =>
        i.printStackTrace()
    }
  }

  override def toString: String = {
    if (size > 0) {
      val stringBuilder: StringBuilder = new StringBuilder()
      stringBuilder.append("[")
      forEach(item => stringBuilder.append(s"$item, "))
      stringBuilder.dropRight(2).append("]").toString()
    } else "[]"
  }

  private def isElementIndex(index: Int): Boolean = {
    index >= 0 && index < size
  }

  private def isPositionIndex(index: Int): Boolean = {
    index >= 0 && index <= size
  }

  private def outOfBoundsMsg(index: Int): String = {"Index: " + index + ", Size: " + size}

  private def checkElementIndex(index: Int): Unit = {
    if (!isElementIndex(index)) throw new IndexOutOfBoundsException(outOfBoundsMsg(index))
  }

  private def checkPositionIndex(index: Int): Unit = {
    if (!isPositionIndex(index)) throw new IndexOutOfBoundsException(outOfBoundsMsg(index))
  }

  private def linkLast(value: AnyRef): Unit = {
    val l: Node = tail
    val newNode: Node = Node(value, l, null)
    tail = newNode
    if (l == null) {
      head = newNode
    } else {
      l.next = newNode
    }
    size += 1
  }

  private def linkBefore(value: AnyRef, next: Node): Unit = {
    val pred = next.prev
    val newNode = new Node(value, pred, next)
    next.prev = newNode
    if (pred == null) head = newNode
    else pred.next = newNode
    size += 1
  }

  private def unlink (x: Node): AnyRef = {
    val value: AnyRef = x.value
    val next: Node = x.next
    val prev: Node = x.prev
    if (prev == null) head = next
    else {
      prev.next = next
      x.prev = null
    }
    if (next == null) tail = prev
    else {
      next.prev = prev
      x.next = null
    }
    x.value = null
    size -= 1
    value
  }

  private def getNode(index: Int) = {
    if (index < (size >> 1)) {
      var node = head
      var i = 0
      while (i < index) {
        node = node.next; i += 1
      }
      node
    } else {
      var node = tail
      var i = size - 1
      while (index < i) {
        node = node.prev; i -= 1
      }
      node
    }
  }

  private def mergeSort(node: Node): Node = {
    if (node == null || node.next == null) return node

    val middle = getMiddle(node)
    val nextOfMiddle = middle.next
    middle.next = null
    if (nextOfMiddle != null) nextOfMiddle.prev = null

    val left = mergeSort(node)
    val right = mergeSort(nextOfMiddle)

    merge(left, right)
  }

  private def getMiddle(start: Node): Node = {
    var slow = start
    var fast = start
    while (fast.next != null && fast.next.next != null) {
      slow = slow.next
      fast = fast.next.next
    }
    slow
  }

  private def merge(left: Node, right: Node): Node = {
    val dummy = new Node(null, null, null)
    var tail = dummy

    var l = left
    var r = right

    while (l != null && r != null) {
      if (userType.getTypeComparator.compare(l.value, r.value) <= 0) {
        tail.next = l
        l.prev = tail
        l = l.next
      } else {
        tail.next = r
        r.prev = tail
        r = r.next
      }
      tail = tail.next
    }

    tail.next = if (l != null) l else r
    if (tail.next != null) tail.next.prev = tail

    val sortedHead = dummy.next
    if (sortedHead != null) sortedHead.prev = null
    sortedHead
  }
}

object DoubleLinkedList {
  def load(filename: String): DoubleLinkedList = {
    var loaded: DoubleLinkedList = null
    try {
      val inputStream: ObjectInputStream = new ObjectInputStream(new FileInputStream(filename))
      loaded = inputStream.readObject().asInstanceOf[DoubleLinkedList]
      inputStream.close()
    } catch {
      case i: IOException =>
        i.printStackTrace()
    }
    loaded
  }
}