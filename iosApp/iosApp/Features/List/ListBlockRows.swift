import SwiftUI

// The rows of « Ma liste » drawn as the charter's blocks, in a SwiftUI `List`.

enum BlockPosition {
    case single, first, middle, last

    init(index: Int, count: Int) {
        switch (index, count) {
        case (_, 1): self = .single
        case (0, _): self = .first
        case (count - 1, _): self = .last
        default: self = .middle
        }
    }

    var roundsTop: Bool { self == .single || self == .first }
    var roundsBottom: Bool { self == .single || self == .last }
}

/// One row's share of a list block: Surface, Trait border, radius 20 on the block's outer corners, and a Trait léger
/// separator under every row but the last. The border of the hidden edges is pushed outside and clipped.
struct BlockRowBackground: View {
    let position: BlockPosition

    var body: some View {
        let radius = Radius.block
        let shape = UnevenRoundedRectangle(
            topLeadingRadius: position.roundsTop ? radius : 0,
            bottomLeadingRadius: position.roundsBottom ? radius : 0,
            bottomTrailingRadius: position.roundsBottom ? radius : 0,
            topTrailingRadius: position.roundsTop ? radius : 0
        )
        shape
            .fill(Palette.surface)
            .overlay { shape.strokeBorder(Palette.line, lineWidth: 1) }
            .padding(.top, position.roundsTop ? 0 : -2)
            .padding(.bottom, position.roundsBottom ? 0 : -2)
            .overlay(alignment: .bottom) {
                if !position.roundsBottom {
                    Rectangle().fill(Palette.lineLight).frame(height: 1).padding(.horizontal, 1)
                }
            }
            .clipped()
    }
}

extension View {
    /// A row without background or separator, `horizontal` points from the screen edges.
    func plainListRow(top: CGFloat = 0, horizontal: CGFloat = 0) -> some View {
        listRowInsets(EdgeInsets(top: top, leading: horizontal, bottom: 0, trailing: horizontal))
            .listRowSeparator(.hidden)
            .listRowBackground(Color.clear)
    }

    /// A row of a list block, 16 points from the screen edges.
    func blockListRow(index: Int, count: Int) -> some View {
        listRowInsets(EdgeInsets(top: 0, leading: Spacing.block, bottom: 0, trailing: Spacing.block))
            .listRowSeparator(.hidden)
            .listRowBackground(
                BlockRowBackground(position: BlockPosition(index: index, count: count))
                    .padding(.horizontal, Spacing.block)
            )
    }
}
