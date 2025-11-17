package com.mynk8.pybook.cell.utils

@JvmInline
value class RopeWeight(val value: Int)

sealed class Rope {
    abstract val weight: RopeWeight
    abstract fun render(output: StringBuilder)
    abstract fun index(i: Int): Char

    class Leaf(private val text: CharArray) : Rope() {
        constructor(str: String) : this(str.toCharArray())

        override val weight: RopeWeight = RopeWeight(text.size)

        override fun render(output: StringBuilder) {
            output.append(text)
        }

        override fun index(i: Int): Char = text[i]

        fun substring(start: Int, end: Int): Leaf = Leaf(text.copyOfRange(start, end))

        val size: Int get() = text.size

        fun toCharArray(): CharArray = text
    }

    class BNode private constructor(
        private val children: Array<Rope>,
        private val weights: IntArray,
        val size: Int
    ) : Rope() {
        override val weight: RopeWeight = RopeWeight(weights[size - 1])

        override fun render(output: StringBuilder) {
            var i = 0
            while (i < size) {
                children[i].render(output)
                i++
            }
        }

        override fun index(i: Int): Char {
            val childIdx = findChildIndex(i)
            val offset = if (childIdx == 0) 0 else weights[childIdx - 1]
            return children[childIdx].index(i - offset)
        }

        fun findChildIndex(i: Int): Int {
            var left = 0
            var right = size - 1
            while (left < right) {
                val mid = (left + right) ushr 1
                if (i < weights[mid]) right = mid
                else left = mid + 1
            }
            return left
        }

        fun getChild(i: Int): Rope = children[i]

        fun getWeight(i: Int): Int = weights[i]

        companion object {
            @JvmStatic
            fun create(children: List<Rope>): BNode {
                val size = children.size
                val array = arrayOfNulls<Rope>(MAX_CHILDREN)
                val weights = IntArray(MAX_CHILDREN)
                var cumulative = 0

                var i = 0
                while (i < size) {
                    val child = children[i]
                    array[i] = child
                    cumulative += child.weight.value
                    weights[i] = cumulative
                    i++
                }

                return BNode(array as Array<Rope>, weights, size)
            }

            @JvmStatic
            fun create(vararg children: Rope): BNode {
                val size = children.size
                val array = arrayOfNulls<Rope>(MAX_CHILDREN)
                val weights = IntArray(MAX_CHILDREN)
                var cumulative = 0

                var i = 0
                while (i < size) {
                    val child = children[i]
                    array[i] = child
                    cumulative += child.weight.value
                    weights[i] = cumulative
                    i++
                }

                return BNode(array as Array<Rope>, weights, size)
            }
        }

        fun needsSplit(): Boolean = size > MAX_CHILDREN

        fun split(): Pair<BNode, BNode> {
            val mid = size ushr 1
            val leftList = ArrayList<Rope>(mid)
            val rightList = ArrayList<Rope>(size - mid)

            var i = 0
            while (i < mid) {
                leftList.add(children[i])
                i++
            }
            while (i < size) {
                rightList.add(children[i])
                i++
            }

            return Pair(create(leftList), create(rightList))
        }

        fun childrenList(): List<Rope> {
            val list = ArrayList<Rope>(size)
            var i = 0
            while (i < size) {
                list.add(children[i])
                i++
            }
            return list
        }
    }

    companion object {
        private const val MAX_CHILDREN = 8
        private const val MIN_CHILDREN = 4
        private const val LEAF_SIZE = 128

        private val EMPTY = Leaf(CharArray(0))

        @JvmStatic
        fun of(str: String): Rope {
            if (str.length <= LEAF_SIZE) return Leaf(str)

            val leaves = ArrayList<Rope>((str.length / LEAF_SIZE) + 1)
            var pos = 0
            while (pos < str.length) {
                val end = minOf(pos + LEAF_SIZE, str.length)
                leaves.add(Leaf(str.substring(pos, end)))
                pos = end
            }

            return buildTree(leaves)
        }

        @JvmStatic
        private tailrec fun buildTree(nodes: ArrayList<Rope>): Rope {
            if (nodes.size == 1) return nodes[0]

            val parents = ArrayList<Rope>((nodes.size / MIN_CHILDREN) + 1)
            var i = 0
            while (i < nodes.size) {
                val end = minOf(i + MAX_CHILDREN, nodes.size)
                parents.add(BNode.create(nodes.subList(i, end)))
                i = end
            }

            return buildTree(parents)
        }

        @JvmStatic
        fun concat(a: Rope, b: Rope): Rope {
            return when {
                a is Leaf && b is Leaf && a.size + b.size <= LEAF_SIZE -> {
                    val combined = CharArray(a.size + b.size)
                    a.toCharArray().copyInto(combined, 0, 0, a.size)
                    b.toCharArray().copyInto(combined, a.size, 0, b.size)
                    Leaf(combined)
                }
                a is BNode && b is BNode && a.size + b.size <= MAX_CHILDREN -> {
                    val merged = ArrayList<Rope>(a.size + b.size)
                    var i = 0
                    while (i < a.size) {
                        merged.add(a.getChild(i))
                        i++
                    }
                    i = 0
                    while (i < b.size) {
                        merged.add(b.getChild(i))
                        i++
                    }
                    BNode.create(merged)
                }
                else -> BNode.create(a, b)
            }
        }
    }

    fun render(): String {
        val output = StringBuilder(weight.value)
        render(output)
        return output.toString()
    }

    fun insert(index: Int, str: String): Rope {
        val (leftPart, rightPart) = split(index)
        val insertRope = of(str)
        return rebalance(concat(concat(leftPart, insertRope), rightPart))
    }

    fun split(idx: Int): Pair<Rope, Rope> {
        return when (this) {
            is Leaf -> {
                when {
                    idx <= 0 -> Pair(EMPTY, this)
                    idx >= size -> Pair(this, EMPTY)
                    else -> Pair(substring(0, idx), substring(idx, size))
                }
            }
            is BNode -> {
                val childIdx = findChildIndex(idx)
                val offset = if (childIdx == 0) 0 else getWeight(childIdx - 1)
                val (childLeft, childRight) = getChild(childIdx).split(idx - offset)

                val leftChildren = ArrayList<Rope>(childIdx + 1)
                var i = 0
                while (i < childIdx) {
                    leftChildren.add(getChild(i))
                    i++
                }
                if (childLeft.weight.value > 0) leftChildren.add(childLeft)

                val rightChildren = ArrayList<Rope>(size - childIdx)
                if (childRight.weight.value > 0) rightChildren.add(childRight)
                i = childIdx + 1
                while (i < size) {
                    rightChildren.add(getChild(i))
                    i++
                }

                val left = when (leftChildren.size) {
                    0 -> EMPTY
                    1 -> leftChildren[0]
                    else -> BNode.create(leftChildren)
                }

                val right = when (rightChildren.size) {
                    0 -> EMPTY
                    1 -> rightChildren[0]
                    else -> BNode.create(rightChildren)
                }

                Pair(left, right)
            }
        }
    }

    private fun rebalance(rope: Rope): Rope {
        var current = rope
        while (current is BNode && current.needsSplit()) {
            val (left, right) = current.split()

            // Recursively rebalance children if needed
            val balancedLeft = if (left is BNode && left.needsSplit()) {
                rebalanceDeep(left)
            } else left

            val balancedRight = if (right is BNode && right.needsSplit()) {
                rebalanceDeep(right)
            } else right

            current = concat(balancedLeft, balancedRight)
        }
        return current
    }

    private fun rebalanceDeep(node: BNode): Rope {
        // Use a stack-based approach to avoid deep recursion
        val stack = ArrayDeque<Rope>()
        stack.addLast(node)
        val balanced = ArrayDeque<Rope>()

        while (stack.isNotEmpty()) {
            val current = stack.removeLast()

            if (current is BNode && current.needsSplit()) {
                val (left, right) = current.split()
                stack.addLast(right)
                stack.addLast(left)
            } else {
                balanced.addFirst(current)
            }
        }

        // Rebuild from balanced nodes
        var result = balanced.removeFirst()
        while (balanced.isNotEmpty()) {
            result = concat(result, balanced.removeFirst())
        }

        return result
    }
}