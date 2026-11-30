import Shared
import SwiftUI

/// A section of « Ma liste »: its overline (« CRÈMERIE », « Autres ») and, while a line is not checked,
/// « Tout cocher ».
struct ListSectionHeader: View {
    let section: ListSectionUi
    let onCheckAll: () -> Void

    var body: some View {
        let title = section.title.map { Text(verbatim: $0) } ?? Text("Autres")
        HStack(spacing: 8) {
            Overline(text: title)
                .padding(.horizontal, 6)
                .frame(maxWidth: .infinity, alignment: .leading)
            if section.canCheckAll {
                Button(action: onCheckAll) {
                    Text("Tout cocher")
                        .textStyle(.secondaryStrong)
                }
                .buttonStyle(.text)
                .accessibilityLabel(Text("Tout cocher\u{00A0}: ") + title)
            }
        }
        // Same height with or without the button: the list does not jump when the section gets checked.
        .frame(minHeight: Target.minimum)
    }
}
