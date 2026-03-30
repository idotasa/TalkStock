package com.idz.talkstock.features.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.idz.talkstock.R

class CommentsBottomSheetFragment : BottomSheetDialogFragment() {

    private val viewModel: FeedViewModel by activityViewModels()
    private lateinit var postId: String
    private lateinit var commentsAdapter: CommentsAdapter

    companion object {
        fun newInstance(postId: String): CommentsBottomSheetFragment {
            val frag = CommentsBottomSheetFragment()
            val args = Bundle()
            args.putString("postId", postId)
            frag.arguments = args
            return frag
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        postId = arguments?.getString("postId") ?: ""
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_comments_bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvComments = view.findViewById<RecyclerView>(R.id.rvComments)
        val etInput = view.findViewById<EditText>(R.id.etCommentInput)
        val btnSend = view.findViewById<ImageButton>(R.id.btnSendComment)

        commentsAdapter = CommentsAdapter()
        rvComments.layoutManager = LinearLayoutManager(context)
        rvComments.adapter = commentsAdapter

        viewModel.posts.observe(viewLifecycleOwner) { posts ->
            val postUi = posts.find { it.post.id == postId } ?: return@observe
            val avatarMap = postUi.commentAvatars
            val commentUis = postUi.post.comments
                .sortedBy { it.timestamp }
                .map { comment ->
                    CommentUi(comment, avatarMap[comment.ownerId] ?: comment.userProfileImage)
                }
            commentsAdapter.submitList(commentUis)
            if (commentUis.isNotEmpty()) {
                rvComments.scrollToPosition(commentUis.size - 1)
            }
        }

        btnSend.setOnClickListener {
            val text = etInput.text.toString().trim()
            if (text.isNotEmpty()) {
                viewModel.addComment(postId, text)
                etInput.text.clear()
            }
        }
    }
}
