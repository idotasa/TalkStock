package com.idz.talkstock.base

import com.idz.talkstock.model.Post
import com.idz.talkstock.model.User

typealias PostsCompletion = (List<Post>) -> Unit
typealias PostCompletion = (Post) -> Unit
typealias UserCompletion = (User) -> Unit
typealias Completion = () -> Unit
typealias StringCompletion = (String?) -> Unit
typealias BooleanCompletion = (Boolean) -> Unit
