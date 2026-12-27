package org.w0rd3r.movauncher.feature.home

import org.w0rd3r.movauncher.model.AppItem

internal fun List<AppItem>.folderRows() = map { FolderChild.App(it.key.hashCode().toLong(), it) }
