package processor

import java.lang.Exception

fun main() {

    while(true) {
        println("1. Add matrices\n" +
                "2. Multiply matrix by a constant\n" +
                "3. Multiply matrices\n" +
                "4. Transpose matrix\n" +
                "5. Calculate a determinant\n" +
                "6. Inverse matrix\n" +
                "0. Exit")
        print("Your choice: ")
        try{
            val res = when(readln()){
                "1" -> addMatrix()
                "2" -> multiConst()
                "3" -> multiMatrix()
                "4" -> transform()
                "5" -> determinant()
                "6" -> inverseMatrix()
                else -> return
            }

            println("The result is:")
            println(res)
        } catch (e: Exception){
            println("The operation cannot be performed.")
        }
    }
}

fun addMatrix(): Matrix {
    val matrix1 = readMatrix("Enter size of first matrix", "Enter first matrix")
    val matrix2 = readMatrix("Enter size of second matrix", "Enter second matrix")

    matrix1.sum(matrix2)

    return matrix1
}

fun multiConst(): Matrix {
    val matrix = readMatrix()
    print("Enter constant: ")
    val constValue = readln().toDouble()

    matrix.multiConst(constValue)

    return matrix
}

fun multiMatrix(): Matrix {
    val matrix1 = readMatrix("Enter size of first matrix", "Enter first matrix")
    val matrix2 = readMatrix("Enter size of second matrix", "Enter second matrix")

    return matrix1.multiMatrix(matrix2)
}

fun transform(): Matrix {
    println("1. Main diagonal\n" +
            "2. Side diagonal\n" +
            "3. Vertical line\n" +
            "4. Horizontal line")

    val methodTransform = when(readln()) {
        "1" -> MatrixTransform.TRANSPOSE_MAIN
        "2" -> MatrixTransform.TRANSPOSE_SIDE
        "3" -> MatrixTransform.FLIP_VERTICAL
        "4" -> MatrixTransform.FLIP_HORIZONTAL
        else -> MatrixTransform.NONE
    }

    val matrix = readMatrix()

    return methodTransform.apply(matrix)


}

fun determinant(): Double {
    val matrix = readMatrix()

    return matrix.calcDeterminant()
}

fun inverseMatrix(): Matrix{
    val matrix = readMatrix()
    print("Enter constant: ")

    return matrix.inverse()
}

private fun readMatrix(strSize: String = "Enter size of matrix", strMatrix: String = "Enter matrix"): Matrix{
    print("$strSize: ")
    val (height, wight) = readln().split(" ").map { it.toInt() }
    val matrix = Matrix(wight, height)

    println("$strMatrix: ")
    for(i in 0 until height){
        matrix[i] = readln().split(" ").map { it.toDouble() }.toDoubleArray()
    }
     return matrix
}
