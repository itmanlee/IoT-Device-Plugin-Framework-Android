package com.git.linkeasytest

import com.bumptech.glide.annotation.GlideModule
import com.bumptech.glide.module.AppGlideModule

/**
 * 应用里只能有一个 [AppGlideModule]。留空即可，注解处理器会把各库的 LibraryGlideModule 收进来。
 */
@GlideModule
class LinkEasyAppGlideModule : AppGlideModule()
