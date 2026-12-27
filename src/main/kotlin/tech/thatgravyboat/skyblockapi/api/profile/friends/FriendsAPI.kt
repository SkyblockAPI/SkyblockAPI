package tech.thatgravyboat.skyblockapi.api.profile.friends

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.suggestion.SuggestionProvider
import me.owdding.ktmodules.Module
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import tech.thatgravyboat.skyblockapi.api.data.stored.FriendStorage
import tech.thatgravyboat.skyblockapi.api.data.stored.PlayerCacheStorage
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.chat.ChatReceivedEvent
import tech.thatgravyboat.skyblockapi.api.events.hypixel.FriendEvent
import tech.thatgravyboat.skyblockapi.api.events.hypixel.GuildEvent
import tech.thatgravyboat.skyblockapi.api.events.location.ServerDisconnectEvent
import tech.thatgravyboat.skyblockapi.api.events.misc.PlayerCacheUpdate
import tech.thatgravyboat.skyblockapi.api.events.misc.RegisterSkyblockApiCommandsEvent
import tech.thatgravyboat.skyblockapi.utils.devutils.debugToggle
import tech.thatgravyboat.skyblockapi.utils.extentions.pluralize
import tech.thatgravyboat.skyblockapi.utils.extentions.toIntValue
import tech.thatgravyboat.skyblockapi.utils.regex.CommonRegexes
import tech.thatgravyboat.skyblockapi.utils.regex.RegexGroup
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.find
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.findGroup
import tech.thatgravyboat.skyblockapi.utils.regex.component.find
import tech.thatgravyboat.skyblockapi.utils.regex.component.toComponentRegex
import tech.thatgravyboat.skyblockapi.utils.regex.findWhen
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.Text.clickToCopyClipboard
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextProperties.stripped
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.bold
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.hover
import tech.thatgravyboat.skyblockapi.utils.text.TextUtils.splitLines
import java.util.UUID

@Suppress("unused")
@Module
public object FriendsAPI {

    //region Regex
    private val regexGroup = RegexGroup.CHAT.group("friend")
    private val listGroup = regexGroup.group("list")

    private val addedFriendRegex = regexGroup.create(
        "add",
        "^You are now friends with (?:\\[.+] )?(?<name>[a-zA-Z0-9_]+)",
    )
    private val removedFriendRegex = regexGroup.create(
        "remove",
        "^You removed (?:\\[.+] )?(?<name>[a-zA-Z0-9_]+) from your friends list!",
    )
    private val otherRemoveFriendRegex = regexGroup.create(
        "other.remove",
        "^(?:\\[.+] )?(?<name>[a-zA-Z0-9_]+) removed you from their friends list!"
    )

    private val addedBestFriendRegex = regexGroup.create(
        "bestfriend.add",
        "^(?:\\[.+] )?(?<name>[a-zA-Z0-9_]+) is now a best friend!",
    )
    private val removeBestFriendRegex = regexGroup.create(
        "bestfriend.remove",
        "^(?:\\[.+] )?(?<name>[a-zA-Z0-9_]+) is no longer a best friend!",
    )

    private val pageFriendsListRegex = listGroup.create(
        "page",
        "^\\s*(?:<<)? Friends \\(Page (?<current>\\d+) of (?<max>\\d+)\\)",
    )
    private val friendEntryListRegex = listGroup.create(
        "entry",
        "^(?<name>\\S+?)(?<nick>\\*)? is ",
    ).toComponentRegex()
    private val friendEntryHoverNameRegex = listGroup.create(
        "entry.hover",
        "Click here to view (?<name>[a-zA-Z0-9_]+)'s profile",
    )

    private val friendJoinLeaveRegex = regexGroup.create(
        "joinleave",
        "^Friend > (?<name>\\S+) (?<action>joined|left)",
    )
    //endregion

    public val friends: List<Friend>
        get() = FriendStorage.friends

    public fun isFriend(name: String): Boolean = FriendStorage.getFriend(name) != null

    public fun isFriend(uuid: UUID): Boolean = FriendStorage.getFriend(uuid) != null

    public fun isBestFriend(name: String): Boolean = FriendStorage.getFriend(name)?.bestFriend ?: false

    public fun isBestFriend(uuid: UUID): Boolean = FriendStorage.getFriend(uuid)?.bestFriend ?: false

    public fun getFriend(name: String): Friend? = FriendStorage.getFriend(name)

    // Dealing with friends list
    private val seenPages = mutableSetOf<Int>()
    private var maxPage: Int? = null
    private var isInFriendsList = false
    private val foundFriends: MutableSet<String> = mutableSetOf()

    private val debug = debugToggle("friends_api", "Allows you to see what messages get detected by FriendsAPI, and what they do")

    /** Sends [message] as a debug message with some information about [friend] as hover */
    private inline fun friendDebugMessage(friend: Friend, message: () -> String) {
        debug.message {
            Text.of(message()) {
                hover = Text.multiline(
                    "uuid: ${friend.uuid}",
                    "bestFriend: ${friend.bestFriend}",
                    "nick: ${friend.nickname}",
                )
            }
        }
    }

    @Subscription(priority = Int.MIN_VALUE)
    internal fun onChat(event: ChatReceivedEvent.Pre) {
        val components = event.component.splitLines()
        if (components.size == 1) {
            handleSingleLine(components.first())
            return
        }
        if (handleFriendsList(components)) return
        for (component in components) {
            if (handleSingleLine(component)) break
        }
    }

    @Subscription(GuildEvent.Join::class, GuildEvent.Leave::class)
    private fun onGuildMember() = resetListSearch()

    private fun resetListSearch() {
        if (isInFriendsList) debug.message { "Resetting friend list search state" }
        seenPages.clear()
        maxPage = null
        isInFriendsList = false
        foundFriends.clear()
    }

    private fun updateFriend(name: String, bestFriend: Boolean) {
        val [friend, updated] = FriendStorage.updateFriend(
            name = name,
            uuid = PlayerCacheStorage.getPlayerUUID(name),
            bestFriend = bestFriend
        )
        if (updated) friendDebugMessage(friend) { "Updated friend: ${friend.name}" }
        else friendDebugMessage(friend) { "Didn't update friend: ${friend.name}" }
    }

    private fun handleFriendsList(components: List<Component>): Boolean {
        val secondLine = components[1]
        return pageFriendsListRegex.find(secondLine.stripped, "current", "max") { [current, max] ->
            val currentPos = current.toIntValue()
            val maxPos = max.toIntValue()

            seenPages.add(currentPos)
            if (maxPage == null) {
                debug.message { "Starting friend list search state with $maxPos pages" }
                maxPage = maxPos
            }

            if (maxPos != maxPage) {
                resetListSearch()
            } else {
                maxPage = maxPos
                isInFriendsList = true
            }

            for (i in 2 until components.lastIndex) {
                val lineComponent = components[i]
                friendEntryListRegex.find(lineComponent) friendsList@{
                    val component = it["name"] ?: return@friendsList
                    var nick: String? = null
                    val name: String
                    val isNick = it["nick"] != null
                    if (isNick) {
                        nick = component.stripped
                        val value = component.style.hoverEvent as? HoverEvent.ShowText ?: return@friendsList
                        name = friendEntryHoverNameRegex.findGroup(value.value().stripped, "name") ?: return@friendsList
                    } else {
                        name = component.stripped
                    }
                    val isBestFriend = component.string.contains("§l")
                    var uuid = CommonRegexes.getUuidFromViewProfile(component)

                    // if uuid isn't null, we update it. if it is null, we try to find it in cache
                    if (uuid != null) PlayerCacheStorage.updatePlayer(uuid, name)
                    else uuid = PlayerCacheStorage.getPlayerUUID(name)

                    val [friend, updated] = FriendStorage.updateFriend(name, uuid, isBestFriend, nick)
                    if (updated) friendDebugMessage(friend) { "Updated friend: ${friend.name}" }
                    else friendDebugMessage(friend) { "Didn't update friend: ${friend.name}" }
                    foundFriends += name
                }
            }

            if (isInFriendsList && seenPages.size == maxPage) {
                debug.message {
                    val friendsToRemove = friends.mapTo(mutableSetOf(), Friend::name) - foundFriends
                    val size = friendsToRemove.size
                    Text.of("Finished going through all friends list uninterrupted, removing $size ${pluralize(size, "friend")}") {
                        if (friendsToRemove.isNotEmpty()) clickToCopyClipboard("Removed friends") { friendsToRemove.joinToString("\n") }
                    }
                }
                FriendStorage.removeFriends { it.name !in foundFriends }
                resetListSearch()
            }
        }
    }

    private fun handleSingleLine(component: Component): Boolean {
        return handleMessage(component.stripped).also { if (it) resetListSearch() }
    }

    private fun handleMessage(message: String): Boolean {
        return findWhen(message) {
            case(friendJoinLeaveRegex, "name", "action") { [name, action] ->
                val friend = FriendStorage.addIfAbsent(name)
                val joined = action == "joined"

                if (joined) FriendEvent.Join(friend).post()
                else FriendEvent.Leave(friend).post()
                friendDebugMessage(friend) { "Online status update: ${friend.name} ($action)" }
            }
            case(addedFriendRegex, "name") { [name] ->
                updateFriend(name, bestFriend = false)
            }
            case(removedFriendRegex, "name") { [name] ->
                val updated = FriendStorage.removeFriend(name)
                if (updated) debug.message { "Removed friends with name: $name" }
                else debug.message { "No friends existed with name: $name" }
            }
            case(otherRemoveFriendRegex, "name") { [name] ->
                val updated = FriendStorage.removeFriend(name)
                if (updated) debug.message { "Removed friends with name: $name" }
                else debug.message { "No friends existed with name: $name" }
            }
            case(addedBestFriendRegex, "name") { [name] ->
                updateFriend(name, bestFriend = true)
            }
            case(removeBestFriendRegex, "name") { [name] ->
                updateFriend(name, bestFriend = true)
            }
        }
    }

    @Subscription
    internal fun onCommandsRegistration(event: RegisterSkyblockApiCommandsEvent) {
        val provider = SuggestionProvider<FabricClientCommandSource> { _, builder ->
            val friends = friends.map { it.name }
            SuggestionContext.suggest(friends, builder)
        }
        event.register("friends") {
            then("add name", StringArgumentType.string()) {
                callback {
                    val name = StringArgumentType.getString(this, "name") ?: return@callback
                    FriendStorage.removeFriend(name)
                    FriendStorage.forceAddFriend(name)
                    Text.sendDebug("Added $name to friends list.")
                }
            }
            then("remove name", StringArgumentType.string(), provider) {
                callback {
                    val name = StringArgumentType.getString(this, "name") ?: return@callback
                    FriendStorage.removeFriend(name)
                    Text.sendDebug("Removed $name from friends list.")
                }
            }
            then("list") {
                callback {
                    val friends = friends
                    if (friends.isEmpty()) {
                        Text.sendDebug("You have no friends. :(")
                        return@callback
                    }
                    Text.sendDebug("Friends (${friends.size}):")
                    friends.forEach { (val name, val bestFriend, val nickname) ->
                        Text.sendDebug(" - $name") {
                            if (bestFriend) {
                                val friendText = Text.of(" (Best Friend)") {
                                    this.color = TextColor.GREEN
                                    this.bold = true
                                }
                                append(friendText)
                            }
                            if (nickname != null) {
                                val friendText = Text.of(" (Nick: $nickname)") {
                                    this.color = TextColor.YELLOW
                                }
                                append(friendText)
                            }
                        }
                    }
                }
            }
            then("check name", StringArgumentType.string()) {
                callback {
                    val name = StringArgumentType.getString(this, "name") ?: return@callback
                    val friend = FriendStorage.getFriend(name)
                    if (friend == null) {
                        Text.sendDebug("$name is not your friend.")
                        return@callback
                    }
                    val bestFriend = if (friend.bestFriend) "Best Friend" else "Friend"
                    val friendText = Text.of(bestFriend) {
                        this.color = TextColor.GREEN
                        this.bold = friend.bestFriend
                    }
                    Text.sendDebug("${friend.name} is your ") {
                        append(friendText)
                        if (friend.nickname != null) {
                            val nicknameText = Text.of(" (Nick: ${friend.nickname})") {
                                this.color = TextColor.YELLOW
                            }
                            append(nicknameText)
                        }
                    }
                }
            }
            then("clear") {
                callback {
                    FriendStorage.clear()
                    Text.sendDebug("Cleared friends list.")
                }
            }
        }
    }

    @Subscription
    private fun onPlayerCacheUpdate(event: PlayerCacheUpdate) {
        FriendStorage.updateIfNeeded(event.uuid, event.name)
    }

    @Subscription(ServerDisconnectEvent::class)
    private fun onDisconnect() = resetListSearch()

}
