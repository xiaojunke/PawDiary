package com.xiaojunke.pawdiary.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * 头像图片落盘：相册选图（临时授权）和拍照（FileProvider 输出）都统一
 * 复制/保存到 filesDir/avatars/ 下，数据库只存绝对路径，Coil 直接按文件加载。
 */
object ImageStore {

    private const val DIR_NAME = "avatars"

    fun avatarDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** 给拍照输出准备一个空文件（FileProvider 需要已存在或可创建的路径） */
    fun newAvatarFile(context: Context, prefix: String = "avatar"): File {
        return File(avatarDir(context), "${prefix}_${System.currentTimeMillis()}.jpg")
    }

    /** 生成给系统相机写文件的 content:// Uri */
    fun toFileProviderUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /** 把相册选中的 content:// 复制到私有目录，返回新文件绝对路径；失败返回 null */
    fun copyFromUri(context: Context, uri: Uri): String? {
        val target = newAvatarFile(context)
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output -> input.copyTo(output) }
            }
            if (target.length() > 0) target.absolutePath else null
        } catch (e: Exception) {
            target.delete()
            null
        }
    }

    fun delete(path: String) {
        if (path.isNotEmpty()) {
            runCatching { File(path).delete() }
        }
    }
}
