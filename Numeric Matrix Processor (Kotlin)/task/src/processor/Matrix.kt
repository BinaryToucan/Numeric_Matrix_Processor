package processor

class Matrix(val width: Int, val height: Int){
    private var arrays = Array(height){ DoubleArray(width) }

    constructor(matrix: Array<DoubleArray>) : this(matrix.size, matrix[0].size) {
        this.arrays = matrix
    }
    operator fun set(i: Int, v: DoubleArray) {
        arrays[i] = v
    }

    operator fun set(idY: Int, idX: Int, value: Double) {
        arrays[idY][idX] = value
    }

    operator fun get(idY: Int, idX: Int): Double {
        return arrays[idY][idX]
    }

    fun sum(other: Matrix){
        require((width == other.width) && (height == other.height)){"Matrix does not fit in width and height" }

        for(i in 0 until height){
            for(j in 0 until width){
                arrays[i][j] += other[i, j]
            }
        }
    }

    fun multiConst(num: Double){
        for(i in 0 until height){
            arrays[i].forEachIndexed { ind, value ->
                arrays[i][ind] = num * value
            }
        }
    }

    fun multiMatrix(other: Matrix): Matrix{
        require(width == other.height){"Matrix can't be multiple"}

        val resMatrix = Matrix(other.width, height)
        val range = (0 until width)

        for(i in 0 until height){
            for(j in 0 until other.width){
                resMatrix[i, j] = range.sumOf { arrays[i][it]*other[it, j] }
            }
        }
        return resMatrix
    }

    fun calcDeterminant(): Double {
        require(width == height) {"Matrix isn't square"}

        return laplaceExpansion(arrays)
    }

    fun inverse(): Matrix{
        require(width == height){"Matrix should by square"}

        val deter = calcDeterminant()
        check(deter != 0.0){"Inverse matrix does not exist"}
        val size = width
        var resMatrix = Matrix(size, size)

        var markStart = 1
        for(indX in 0 until height){
            var mark = markStart
            for(indY in 0 until width){
                resMatrix[indX, indY] = mark * laplaceExpansion(createSubArray(indX, indY))
                mark *= -1
            }
            markStart *= -1
        }

        resMatrix = MatrixTransform.TRANSPOSE_MAIN.apply(resMatrix)
        resMatrix.multiConst(1/deter)

        return resMatrix
    }

    private fun createSubArray(ignoreX: Int, ignoreY: Int): Array<DoubleArray> {
        val size = width
        val subArr = Array(size - 1){ DoubleArray(size - 1) }
        var deltX = 0
        var deltY = 0

        for(i in 0 until height){
            deltY = 0
            if(i == ignoreX){
                deltX--
                continue
            }
            for(j in 0 until width){
                if(j == ignoreY){
                    deltY--
                    continue
                }
                subArr[i + deltX][j + deltY] = arrays[i][j]
            }
        }

        return subArr
    }

    private fun laplaceExpansion(arr: Array<DoubleArray>): Double{
        val size = arr.size
        if(size == 1) return arr[0][0]

        var mark = 1
        var res = 0.0
        for(index in 0 until size){

            val subArr = Array(size - 1){ DoubleArray(size - 1) }
            for(i in 0 until size - 1){
                var delt = 0
                for(j in 0 until size){
                    if(j == index){
                        delt--
                        continue
                    }
                    subArr[i][j + delt] = arr[i + 1][j]
                }
            }

            res += mark * arr[0][index] * laplaceExpansion(subArr)
            mark *= -1
        }
        return res
    }

    override fun toString(): String {
        return buildString {
            for(i in 0 until height){
                appendLine(arrays[i].joinToString(" ") { String.format("%.3f", it) })
            }
        }
    }
}

enum class MatrixTransform(
    val apply: (Matrix) -> Matrix
) {

    TRANSPOSE_MAIN({ matrix ->
        val width = matrix.width
        val height = matrix.height

        Matrix(
            Array(width) { i ->
                DoubleArray(height) { j -> matrix[j, i] }
            }
        )
    }),

    TRANSPOSE_SIDE({ matrix ->
        val width = matrix.width
        val height = matrix.height

        Matrix(
            Array(width) { i ->
                DoubleArray(height) { j -> matrix[height - 1 - j, width - 1 - i] }
            }
        )
    }),

    FLIP_VERTICAL({ matrix ->
        val width = matrix.width
        val height = matrix.height

        Matrix(
            Array(height) { i ->
                DoubleArray(width) { j -> matrix[i, width - 1 - j] }
            }
        )
    }),

    FLIP_HORIZONTAL({ matrix ->
        val width = matrix.width
        val height = matrix.height

        Matrix(
            Array(height) { i ->
                DoubleArray(width) { j -> matrix[height - 1 - i, j] }
            }
        )
    }),

    NONE({
        matrix -> matrix
    });
}
