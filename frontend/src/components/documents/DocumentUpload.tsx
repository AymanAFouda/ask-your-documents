import { MdOutlineFileUpload } from "react-icons/md";

export default function DocumentUpload() {
    return(
        <div className="shrink-0 border-t-1 border-border py-3 px-4 w-full">
                <label 
                    htmlFor="dropzone-file"
                    className="flex flex-col items-center justify-center w-full h-28 border-2 border-dashed border-border-strong rounded-xl cursor-pointer"
                >
                    <div className="flex flex-col items-center justify-center text-body pt-5 pb-6">
                        <MdOutlineFileUpload size={32} />
                        <p className="mt-1 text-sm font-semibold">Upload your documents</p>
                        <p className="text-xs">Drag and drop your files here or browse</p>
                    </div>
                    <input id="dropzone-file" type="file" className="hidden" />
                </label>
        </div>
    )
}