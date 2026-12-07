package tech.thatgravyboat.skyblockapi.api.data.stored

import tech.thatgravyboat.skyblockapi.api.data.FriendData
import tech.thatgravyboat.skyblockapi.api.data.StoredPlayerData
import tech.thatgravyboat.skyblockapi.api.profile.friends.Friend
import java.util.UUID

internal object FriendStorage {

    private val DATA = StoredPlayerData(
        ::FriendData,
        FriendData.CODEC,
        "friends",
        differentAlphaData = false,
    )

    val friends: List<Friend>
        get() = DATA.get().friends

    fun updateIfNeeded(uuid: UUID, name: String) {
        DATA.edit {
            val friend = friends.find { it.uuid == uuid || it.name == name } ?: return
            if (friend.name == name && friend.uuid == uuid) return
            friends.remove(friend)
            friends.add(friend.copy(name = name, uuid = uuid))
        }
    }

    /**
     * Returns a pair of Friend and Boolean, where Friend is the one with the specified uuid/name,
     * and the Boolean is `true` if this function created/updated said friend
     */
    fun updateFriend(
        name: String,
        uuid: UUID? = null,
        bestFriend: Boolean? = null,
        nickname: String? = null,
    ): Pair<Friend, Boolean> {
        val friends = DATA.get().friends
        val friend = friends.find {
            (uuid != null && it.uuid == uuid) || it.name == name
        }
        if (friend == null) {
            val newFriend = Friend(name, uuid, bestFriend ?: false, nickname)
            friends.add(newFriend)
            save()
            return newFriend to true
        }
        if (friend.name == name && friend.uuid == uuid && friend.bestFriend == bestFriend && friend.nickname == nickname) {
            return friend to false
        }
        friends.remove(friend)
        val newUuid = uuid ?: friend.uuid
        val newBestFriend = bestFriend ?: friend.bestFriend
        val newNickname = nickname ?: friend.nickname
        val newFriend = Friend(name, newUuid, newBestFriend, newNickname)
        friends.add(newFriend)
        save()
        return newFriend to true
    }

    fun forceAddFriend(name: String): Friend {
        val friend = Friend(name, null, false, null)
        DATA.get().friends.add(friend)
        save()
        return friend
    }

    fun addIfAbsent(name: String): Friend {
        val friend = friends.find { it.name.equals(name, true) }
        return friend ?: forceAddFriend(name)
    }

    /** Returns `true` if it removed any friends with this name */
    fun removeFriend(name: String): Boolean = removeFriends { it.name.equals(name, true) }

    /** Returns `true` if it removed any friends */
    fun removeFriends(predicate: (Friend) -> Boolean): Boolean {
        return DATA.editIf {
            friends.removeIf(predicate)
        }
    }

    fun getFriend(name: String): Friend? {
        return friends.find { it.name.equals(name, true) }
    }

    fun getFriend(uuid: UUID): Friend? {
        return friends.find { it.uuid == uuid }
    }

    fun clear() {
        DATA.edit {
            friends.clear()
        }
    }

    private fun save() {
        DATA.save()
    }

}
